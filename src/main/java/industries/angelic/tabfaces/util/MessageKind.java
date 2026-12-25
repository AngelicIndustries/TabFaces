package industries.angelic.tabfaces.util;

import industries.angelic.tabfaces.Config;

/** The game messages that get faces next to player names, each with its own switch. */
public enum MessageKind {

    ACHIEVEMENT,
    DEATH,
    JOIN_LEAVE;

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
        return null;
    }

    public boolean isEnabled() {
        switch (this) {
            case ACHIEVEMENT:
                return Config.enableFacesInAchievementMessages;
            case DEATH:
                return Config.enableFacesInDeathMessages;
            default:
                return Config.enableFacesInJoinLeaveMessages;
        }
    }
}
