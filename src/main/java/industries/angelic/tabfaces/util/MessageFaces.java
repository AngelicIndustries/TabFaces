package industries.angelic.tabfaces.util;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;

/** Faces next to the player names in achievement, death and join/leave messages. */
public class MessageFaces {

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
            for (Object arg : ((ChatComponentTranslation) component).getFormatArgs()) {
                if (arg instanceof IChatComponent) {
                    markName((IChatComponent) arg, kind);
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
     * Draws a chat line with faces before its marked names.
     *
     * @return what the drawer returned last, or null if the line has no marked names and nothing was drawn
     */
    public static Integer drawLine(String text, IChatComponent line, int x, int y, int color, TextDrawer drawer) {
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
            if (rl != null) {
                ClientUtil.drawPlayerFace(rl, xCursor + Config.faceXOffset, y - 0.5f, alpha);
                xCursor += 11;
            }
        }
        return drawer.draw(text.substring(drawn), xCursor);
    }

    private static List<Face> findFaces(String text, IChatComponent line) {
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
