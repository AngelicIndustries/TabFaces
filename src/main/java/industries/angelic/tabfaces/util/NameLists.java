package industries.angelic.tabfaces.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;

/** Messages listing players by name, separated by commas: what /list and GTNHLib's /gtnhteam info answer. */
class NameLists {

    private static final String SEPARATOR = ", ";

    // Server Utilities marks vanished players, and "/list uuids" adds ids
    private static final Pattern ENTRY = Pattern
        .compile("(\\[V] )?((?:\u00a7.)*[^\\s\u00a7]+(?:\u00a7.)*)( \\([0-9a-fA-F-]{36}\\))?");

    /** The list with its players' names marked, or null if there are none. */
    static IChatComponent mark(String list, ChatStyle style, MessageKind kind, Predicate<String> isPlayer) {
        IChatComponent marked = new ChatComponentText("").setChatStyle(style.createShallowCopy());
        boolean found = false;
        String[] entries = list.split(SEPARATOR, -1);
        for (int i = 0; i < entries.length; ++i) {
            String end = i < entries.length - 1 ? SEPARATOR : "";
            Matcher entry = ENTRY.matcher(entries[i]);
            String name = entry.matches() ? StringUtils.stripControlCodes(entry.group(2)) : null;
            if (name == null || !isPlayer.test(name)) {
                marked.appendText(entries[i] + end);
                continue;
            }

            found = true;
            if (entry.group(1) != null) {
                marked.appendText(entry.group(1));
            }
            IChatComponent component = PlayerNames.component(entry.group(2), name);
            MessageFaces.markName(component, kind);
            marked.appendSibling(component);
            marked.appendText((entry.group(3) == null ? "" : entry.group(3)) + end);
        }
        return found ? marked : null;
    }

    /**
     * Splits a message with a marked list into lines that fit the chat. The chat does so too, but doesn't know how wide
     * the faces are.
     */
    static List<IChatComponent> wrap(IChatComponent message, GuiNewChat chat) {
        int maxWidth = MathHelper.floor_float(chat.func_146228_f() / chat.func_146244_h());
        List<IChatComponent> lines = new ArrayList<>();
        IChatComponent line = new ChatComponentText("");
        List<IChatComponent> entry = new ArrayList<>();
        int lineWidth = 0;
        int entryWidth = 0;

        // Going through a component gives its parts with the style they have there
        for (Object next : message) {
            IChatComponent part = (IChatComponent) next;
            String text = part.getUnformattedTextForChat();
            if (text.isEmpty()) {
                continue;
            }
            IChatComponent copy = new ChatComponentText(text);
            copy.setChatStyle(part.getChatStyle());
            entry.add(copy);
            entryWidth += ClientUtil.fontRenderer.getStringWidth(
                part.getChatStyle()
                    .getFormattingCode() + text);
            if (part.getChatStyle()
                .getChatClickEvent() instanceof NameClickEvent) {
                entryWidth += MessageFaces.FACE_WIDTH;
            }

            if (text.endsWith(SEPARATOR)) {
                if (lineWidth > 0 && lineWidth + entryWidth > maxWidth) {
                    lines.add(line);
                    line = new ChatComponentText("");
                    lineWidth = 0;
                }
                entry.forEach(line::appendSibling);
                lineWidth += entryWidth;
                entry.clear();
                entryWidth = 0;
            }
        }
        if (lineWidth > 0 && lineWidth + entryWidth > maxWidth) {
            lines.add(line);
            line = new ChatComponentText("");
        }
        entry.forEach(line::appendSibling);
        lines.add(line);
        return lines.size() == 1 ? Collections.singletonList(message) : lines;
    }
}
