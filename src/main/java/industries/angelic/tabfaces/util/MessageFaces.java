package industries.angelic.tabfaces.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;

import industries.angelic.tabfaces.TabFaces;

/** Faces next to player names in chat lines: whoever wrote them, and those in messages of a {@link MessageKind}. */
public class MessageFaces {

    private static final int FACE_WIDTH = 11;

    public interface TextDrawer {

        /** Draws like FontRenderer.drawStringWithShadow and returns what it does. */
        int draw(String text, int x);
    }

    private static class Face {

        final int index;
        final String playerName;

        Face(int index, String playerName) {
            this.index = index;
            this.playerName = playerName;
        }
    }

    /** The message with its player names marked, or the message itself if it isn't one that gets faces. */
    public static IChatComponent markNames(IChatComponent message) {
        if (!containsKnownMessage(message)) {
            return message;
        }
        // In singleplayer the server's own component arrives here
        IChatComponent copy = message.createCopy();
        markNamesIn(copy);
        return copy;
    }

    private static MessageKind kindOf(IChatComponent component) {
        return component instanceof ChatComponentTranslation
            ? MessageKind.fromTranslationKey(((ChatComponentTranslation) component).getKey())
            : null;
    }

    private static boolean containsKnownMessage(IChatComponent component) {
        if (component == null) {
            return false;
        }
        if (kindOf(component) != null) {
            return true;
        }
        for (Object sibling : component.getSiblings()) {
            if (containsKnownMessage((IChatComponent) sibling)) {
                return true;
            }
        }
        return false;
    }

    private static void markNamesIn(IChatComponent component) {
        MessageKind kind = kindOf(component);
        if (kind != null) {
            Object[] args = ((ChatComponentTranslation) component).getFormatArgs();
            for (int i = 0; i < Math.min(kind.nameCount, args.length); ++i) {
                if (args[i] instanceof IChatComponent) {
                    markName((IChatComponent) args[i], kind);
                }
            }
        }
        for (Object sibling : component.getSiblings()) {
            markNamesIn((IChatComponent) sibling);
        }
    }

    private static void markName(IChatComponent name, MessageKind kind) {
        ChatStyle style = name.getChatStyle();
        String playerName = ClientUtil.getUsername(style.getChatClickEvent());
        if (playerName != null) {
            style.setChatClickEvent(
                new NameClickEvent(
                    style.getChatClickEvent(),
                    kind,
                    playerName,
                    StringUtils.stripControlCodes(name.getUnformattedText())));
        }
    }

    /**
     * Draws a chat line with its faces.
     *
     * @return what the drawer returned last, or null if the line has no faces and nothing was drawn
     */
    public static Integer drawLine(String text, IChatComponent line, int x, int y, int color, float faceXOffset,
        TextDrawer drawer) {
        List<Face> faces = findFaces(text, line);
        if (faces.isEmpty()) {
            return null;
        }

        float alpha = (float) (color >> 24 & 255) / 255.0F;
        int xCursor = x;
        int drawn = 0;
        for (Face face : faces) {
            if (face.index > drawn) {
                xCursor = drawer.draw(text.substring(drawn, face.index), xCursor) - 1;
                drawn = face.index;
            }
            ResourceLocation rl = TabFaces.varInstanceClient.clientRegistry
                .getTabMenuResourceLocation(face.playerName, false, -1);
            ClientUtil.drawPlayerFace(rl, xCursor + faceXOffset, y - 0.5f, alpha);
            xCursor += FACE_WIDTH;
        }
        return drawer.draw(text.substring(drawn), xCursor);
    }

    /**
     * Where x on a drawn chat line would be without its faces, which the chat doesn't know of when it looks for the
     * text
     * under the mouse. A face counts as the start of the text after it.
     */
    public static int removeFaces(int x, IChatComponent line) {
        String text = line.getFormattedText();
        for (Face face : findFaces(text, line)) {
            int faceX = ClientUtil.fontRenderer.getStringWidth(text.substring(0, face.index));
            if (x < faceX) {
                break;
            }
            x = Math.max(faceX, x - FACE_WIDTH);
        }
        return x;
    }

    private static List<Face> findFaces(String text, IChatComponent line) {
        if (hasMarkedName(line)) {
            return findMarkedNames(text, line);
        }
        Face sender = findSender(text, line);
        return sender == null ? Collections.emptyList() : Collections.singletonList(sender);
    }

    // Also when faces are off for its kind: a bracket in a whisper isn't around a name
    private static boolean hasMarkedName(IChatComponent line) {
        for (Object sibling : line.getSiblings()) {
            if (((IChatComponent) sibling).getChatStyle()
                .getChatClickEvent() instanceof NameClickEvent) {
                return true;
            }
        }
        return false;
    }

    /** The face of the player who wrote a chat message, before the bracket their name is in. */
    private static Face findSender(String text, IChatComponent line) {
        List<IChatComponent> siblings = line.getSiblings();
        if (siblings.size() <= 2) {
            return null;
        }

        String detectedName = ClientUtil.findUsernameInClickEvents(line);
        int cursor = 0;
        for (int s = 0; s < siblings.size() - 2; ++s) {
            String formatted = siblings.get(s)
                .getFormattedText();
            int index = text.indexOf(formatted, cursor);
            if (index >= 0) {
                cursor = index + formatted.length();
            }
            if (!siblings.get(s)
                .getUnformattedText()
                .equals("<")) {
                continue;
            }

            StringBuilder name = new StringBuilder();
            for (int i = s + 1; i < siblings.size(); ++i) {
                String part = siblings.get(i)
                    .getUnformattedText();
                if (part.startsWith(">")) {
                    String playerName = detectedName != null ? detectedName
                        : StringUtils.stripControlCodes(
                            name.toString()
                                .trim());
                    return index < 0 ? null : new Face(index, playerName);
                }
                name.append(part)
                    .append(" ");
            }
        }

        int bracket = detectedName == null ? -1 : text.indexOf('<');
        return bracket < 0 ? null : new Face(bracket, detectedName);
    }

    private static List<Face> findMarkedNames(String text, IChatComponent line) {
        List<Face> faces = new ArrayList<>();
        NameClickEvent last = null;
        int cursor = 0;
        for (Object sibling : line.getSiblings()) {
            IChatComponent part = (IChatComponent) sibling;
            String formatted = part.getFormattedText();
            // Searched for, since the text can hold more than the line, like TabbyChat's timestamps
            int index = text.indexOf(formatted, cursor);
            if (index < 0) {
                continue;
            }
            cursor = index + formatted.length();

            if (!(part.getChatStyle()
                .getChatClickEvent() instanceof NameClickEvent)) {
                continue;
            }
            NameClickEvent event = (NameClickEvent) part.getChatStyle()
                .getChatClickEvent();
            String shown = StringUtils.stripControlCodes(part.getUnformattedText());
            // One face per name: not for its later parts, nor for the rest of a name wrapped to the next line
            if (event != last && !shown.isEmpty() && event.shownName.startsWith(shown) && event.kind.isEnabled()) {
                faces.add(new Face(index, event.playerName));
                last = event;
            }
        }
        return faces;
    }
}
