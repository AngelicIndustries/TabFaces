package industries.angelic.tabfaces.util;

import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

/** Names that say whose they are, for the server too. */
public class PlayerNames {

    public static final String MSG_COMMAND_PREFIX = "/msg ";

    /** A name as shown, which suggests /msg to the player like vanilla's do. */
    public static IChatComponent component(String shown, String playerName) {
        IChatComponent component = new ChatComponentText(shown);
        component.getChatStyle()
            .setChatClickEvent(
                new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, MSG_COMMAND_PREFIX + playerName + " "));
        return component;
    }
}
