package industries.angelic.tabfaces.compat.serverutilities;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPlayerInfo;

import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.InlineFaces;
import serverutils.data.LeaderboardValue;

/** Players of the leaderboard on screen. */
public class LeaderboardFaces {

    // By identity, as the class has no equals
    private static Map<LeaderboardValue, GameProfile> players = new HashMap<>();

    public static void findPlayers(List<LeaderboardValue> leaderboard) {
        Map<LeaderboardValue, GameProfile> found = new HashMap<>();
        Minecraft mc = Minecraft.getMinecraft();
        if (Config.enableFacesInServerUtilities && mc.thePlayer != null) {
            Set<String> online = new HashSet<>();
            for (Object info : mc.thePlayer.sendQueue.playerInfoList) {
                online.add(((GuiPlayerInfo) info).name);
            }
            for (LeaderboardValue value : leaderboard) {
                UUID id = LeaderboardIds.read(value.value);
                if (id != null || online.contains(value.username)) {
                    found.put(value, new GameProfile(id, value.username));
                }
            }
        }
        players = found;
    }

    /** The row's name with its face, or moved over if only other rows have one. */
    public static String addFace(LeaderboardValue value, String text) {
        if (players.isEmpty()) {
            return text;
        }
        GameProfile player = players.get(value);
        return player == null ? InlineFaces.SPACE + text : InlineFaces.before(player, text);
    }
}
