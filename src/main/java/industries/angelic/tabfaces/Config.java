package industries.angelic.tabfaces;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    private static Configuration config;

    public static boolean forceNewSkinCompat = false;
    public static boolean enableFacesInSidebar;

    public static boolean enableFacesInTabMenu;
    public static boolean showQuestionMarkIfUnknown;
    public static boolean trimTabMenu;
    public static int trimTabMenuMaxColumnWidth;
    public static int trimTabMenuExtraWidth;
    public static int skinTtl;
    public static int skinTtlInterval;
    public static int failedRetrySeconds;

    public static boolean enableFacesInServerMenu;

    public static boolean enableFacesInChat;
    public static boolean enableFacesInTabbyChat;
    public static boolean enableFacesInAchievementMessages;
    public static boolean enableFacesInDeathMessages;
    public static boolean enableFacesInJoinLeaveMessages;
    public static boolean enableFacesInWhispers;
    public static boolean enableFacesInEmotes;
    public static boolean enableFacesInAfkMessages;
    public static boolean enableFacesInPlayerLists;
    public static boolean enableFacesInSalutation;
    public static float faceXOffset;
    public static float faceXOffsetTabbyChat;

    public static boolean enableFacesInTeamGui;
    public static boolean enableFacesInWawla;
    public static boolean enableFacesInTrophies;
    public static boolean enableFacesInServerUtilities;
    public static boolean enableFacesOnGravestones;

    public static boolean debugMode;
    public static boolean debugInjectServerStatusProfiles;
    public static int debugInjectServerStatusProfilesCount;
    public static String debugTabListPrefix;

    public static class Categories {

        public static final String general = "general";
        public static final String tabmenu = "tabmenu";
        public static final String servermenu = "servermenu";
        public static final String chat = "chat";
        public static final String mods = "mods";
        public static final String debug = "debug";
    }

    public static void loadConfig(File configFile) {
        config = new Configuration(configFile);

        try {
            config.load();

            // General
            forceNewSkinCompat = config.getBoolean(
                "forceNewSkinCompat",
                Categories.general,
                forceNewSkinCompat,
                "Force new skin layout rendering. May fix mods similar to Skinport or Simple Skin Backport.");
            enableFacesInSidebar = config.getBoolean(
                "enableFacesInSidebar",
                Categories.general,
                true,
                "Enable the faces of online players in the scoreboard at the side of the screen");

            // Tab Menu
            enableFacesInTabMenu = config.getBoolean(
                "enableFacesInTabMenu",
                Categories.tabmenu,
                true,
                "Enable player faces in the server tab menu");
            showQuestionMarkIfUnknown = config.getBoolean(
                "showQuestionMarkIfUnknown",
                Categories.tabmenu,
                true,
                "Show question mark instead of Steve when a skin can't load");
            trimTabMenu = config
                .getBoolean("trimTabMenu", Categories.tabmenu, true, "Trim tab list to match number of players");
            trimTabMenuMaxColumnWidth = config.getInt(
                "trimTabMenuMaxColumnWidth",
                Categories.tabmenu,
                250,
                50,
                500,
                "Maximum column width in pixels when trim tab menu is enabled. Columns widen to fit the longest player name, up to this cap.");
            trimTabMenuExtraWidth = config.getInt(
                "trimTabMenuExtraWidth",
                Categories.tabmenu,
                0,
                0,
                200,
                "Extra pixels added to measured column width. Useful to account for server rank prefixes that may not be visible during measurement.");
            skinTtl = config.getInt(
                "skinTtl",
                Categories.tabmenu,
                1200,
                60,
                Integer.MAX_VALUE,
                "Seconds before a skin is refreshed");
            skinTtlInterval = config.getInt(
                "skinTtlInterval",
                Categories.tabmenu,
                120,
                10,
                Integer.MAX_VALUE,
                "Interval in seconds for skin GC");
            failedRetrySeconds = config.getInt(
                "failedRetrySeconds",
                Categories.tabmenu,
                60,
                10,
                Integer.MAX_VALUE,
                "Seconds before a failed or placeholder skin resolution is retried");

            // Server Menu
            enableFacesInServerMenu = config.getBoolean(
                "enableFacesInServerMenu",
                Categories.servermenu,
                true,
                "Enable faces in server selection menu");

            // Chat
            enableFacesInChat = config
                .getBoolean("enableFacesInChat", Categories.chat, true, "Enable player faces in chat");
            enableFacesInTabbyChat = config
                .getBoolean("enableFacesInTabbyChat", Categories.chat, true, "Enable faces in Tabby Chat");
            enableFacesInAchievementMessages = config.getBoolean(
                "enableFacesInAchievementMessages",
                Categories.chat,
                true,
                "Enable player faces in achievement messages. Needs faces enabled in the chat used");
            enableFacesInDeathMessages = config.getBoolean(
                "enableFacesInDeathMessages",
                Categories.chat,
                true,
                "Enable player faces in death messages, for the player who died and a player who killed them. Needs faces enabled in the chat used");
            enableFacesInJoinLeaveMessages = config.getBoolean(
                "enableFacesInJoinLeaveMessages",
                Categories.chat,
                true,
                "Enable player faces in join and leave messages. Needs faces enabled in the chat used");
            enableFacesInWhispers = config.getBoolean(
                "enableFacesInWhispers",
                Categories.chat,
                true,
                "Enable player faces in private messages (/tell, /msg, /w). Needs faces enabled in the chat used");
            enableFacesInEmotes = config.getBoolean(
                "enableFacesInEmotes",
                Categories.chat,
                true,
                "Enable player faces in /me messages. Needs faces enabled in the chat used");
            enableFacesInAfkMessages = config.getBoolean(
                "enableFacesInAfkMessages",
                Categories.chat,
                true,
                "Enable player faces in Server Utilities' AFK messages. Needs faces enabled in the chat used. Players with a nickname get one only if the server has TabFaces too");
            enableFacesInPlayerLists = config.getBoolean(
                "enableFacesInPlayerLists",
                Categories.chat,
                true,
                "Enable player faces in the answers to /list and GTNHLib's /gtnhteam info. Needs faces enabled in the chat used");
            enableFacesInSalutation = config.getBoolean(
                "enableFacesInSalutation",
                Categories.chat,
                true,
                "Enable player faces in Salutation's autocomplete list");
            faceXOffset = config.getFloat("faceXOffset", Categories.chat, 1.0f, -10.0f, 10.0f, "Face X offset");
            faceXOffsetTabbyChat = config
                .getFloat("faceXOffsetTabbyChat", Categories.chat, 1.0f, -10.0f, 10.0f, "Face X offset (TabbyChat)");

            // Other mods
            enableFacesInTeamGui = config.getBoolean(
                "enableFacesInTeamGui",
                Categories.mods,
                true,
                "Enable player faces in GTNHLib's team screen");
            enableFacesInWawla = config.getBoolean(
                "enableFacesInWawla",
                Categories.mods,
                true,
                "Enable the owner's face for pets and player heads in Wawla's tooltips");
            enableFacesInTrophies = config.getBoolean(
                "enableFacesInTrophies",
                Categories.mods,
                true,
                "Enable player faces on Amazing Trophies' trophies and in their tooltips");
            enableFacesInServerUtilities = config.getBoolean(
                "enableFacesInServerUtilities",
                Categories.mods,
                true,
                "Enable player faces in Server Utilities' leaderboards and player ranks. Leaderboards show offline players' faces only if the server has TabFaces too");
            enableFacesOnGravestones = config.getBoolean(
                "enableFacesOnGravestones",
                Categories.mods,
                true,
                "Enable the owner's face on OpenBlocks' gravestones. Needs TabFaces on the server too");

            // Debug
            debugMode = config.getBoolean("debugMode", Categories.debug, false, "Enable debug logging");
            debugInjectServerStatusProfiles = config.getBoolean(
                "debugInjectServerStatusProfiles",
                Categories.debug,
                false,
                "Server debug: inject sample player profiles into ping response from config/debug_uuids.json");
            debugInjectServerStatusProfilesCount = config.getInt(
                "debugInjectServerStatusProfilesCount",
                Categories.debug,
                5,
                1,
                10000,
                "Server debug: maximum number of profiles injected from config/debug_uuids.json");
            debugTabListPrefix = config.getString(
                "debugTabListPrefix",
                Categories.debug,
                "",
                "Server debug: prefix added to all player names in the tab list via a scoreboard team. Useful for testing column width with rank-style prefixes. Empty to disable.");

        } catch (Exception e) {
            System.err.println("Error loading config: " + e.getMessage());
        } finally {
            // if (config.hasChanged()) {
            config.save();
            // }
        }
    }

    public static Configuration getRawConfig() {
        return config;
    }
}
