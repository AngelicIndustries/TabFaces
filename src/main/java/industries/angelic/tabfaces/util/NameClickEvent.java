package industries.angelic.tabfaces.util;

import net.minecraft.event.ClickEvent;

/**
 * Marks a player's name in a message of a known kind. The chat splits messages into lines and loses what they were, but
 * keeps the
 * click events.
 */
public class NameClickEvent extends ClickEvent {

    public final MessageKind kind;
    public final String playerName;
    /** The name as the message shows it, without formatting codes */
    public final String shownName;

    public NameClickEvent(ClickEvent original, MessageKind kind, String playerName, String shownName) {
        super(original.getAction(), original.getValue());
        this.kind = kind;
        this.playerName = playerName;
        this.shownName = shownName;
    }
}
