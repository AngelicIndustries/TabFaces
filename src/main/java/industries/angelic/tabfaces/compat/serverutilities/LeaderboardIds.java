package industries.angelic.tabfaces.compat.serverutilities;

import java.util.UUID;

import net.minecraft.event.ClickEvent;
import net.minecraft.util.IChatComponent;

import industries.angelic.tabfaces.util.Util;

/**
 * Server Utilities sends leaderboards with display names only, so a server with TabFaces adds the players' ids to the
 * values, as click events the screen has no use for.
 */
public class LeaderboardIds {

    private static final String PREFIX = "tabfaces:";

    public static IChatComponent write(IChatComponent value, UUID id) {
        if (value == null || id == null) {
            return value;
        }
        IChatComponent copy = value.createCopy();
        copy.getChatStyle()
            .setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, PREFIX + id));
        return copy;
    }

    /** The id the server added, or null. */
    public static UUID read(IChatComponent value) {
        ClickEvent event = value == null ? null
            : value.getChatStyle()
                .getChatClickEvent();
        if (event == null || event.getValue() == null
            || !event.getValue()
                .startsWith(PREFIX)) {
            return null;
        }
        return Util.parseUuid(
            event.getValue()
                .substring(PREFIX.length()));
    }
}
