package industries.angelic.tabfaces.util;

import industries.angelic.tabfaces.Config;

/** The messages that get faces next to player names, each with its own switch. */
public enum MessageKind {

    ACHIEVEMENT(1),
    DEATH(2),
    JOIN_LEAVE(1),
    WHISPER(1),
    EMOTE(1);

    /** How many of the message's first arguments are names. Later ones can be text with other players' names in it. */
    public final int nameCount;

    MessageKind(int nameCount) {
        this.nameCount = nameCount;
    }

    public static MessageKind fromTranslationKey(String key) {
        if (key.startsWith("chat.type.achievement")) {
            return ACHIEVEMENT;
        }
        if (key.startsWith("death.")) {
            return DEATH;
        }
        if (key.startsWith("multiplayer.player.joined") || key.equals("multiplayer.player.left")) {
            return JOIN_LEAVE;
        }
        if (key.equals("commands.message.display.incoming") || key.equals("commands.message.display.outgoing")) {
            return WHISPER;
        }
        if (key.equals("chat.type.emote")) {
            return EMOTE;
        }
        return null;
    }

    public boolean isEnabled() {
        switch (this) {
            case ACHIEVEMENT:
                return Config.enableFacesInAchievementMessages;
            case DEATH:
                return Config.enableFacesInDeathMessages;
            case WHISPER:
                return Config.enableFacesInWhispers;
            case EMOTE:
                return Config.enableFacesInEmotes;
            default:
                return Config.enableFacesInJoinLeaveMessages;
        }
    }
}
