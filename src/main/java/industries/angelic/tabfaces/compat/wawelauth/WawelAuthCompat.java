package industries.angelic.tabfaces.compat.wawelauth;

import java.util.UUID;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ResourceLocation;

import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.TabFaces;
import industries.angelic.wawelauth.api.WawelFaceRendererClient;
import industries.angelic.wawelauth.api.skin.PlayerSkins;

/**
 * Faces from Wawel Auth, where it picks the skin providers: on servers that run it, or joined with one of its accounts.
 * Everywhere else TabFaces finds skins as without Wawel Auth.
 */
public class WawelAuthCompat {

    /** Whether Wawel Auth picks the skin providers for players in the world. */
    public static boolean picksWorldSkins() {
        return PlayerSkins.picksWorldSkins();
    }

    /** A player's skin in the world, by profile or only by name. Null while looked up or for no or a default skin. */
    public static ResourceLocation getWorldSkin(UUID id, String name) {
        try {
            return PlayerSkins.skull(new GameProfile(id, name));
        } catch (Exception e) {
            TabFaces.debug("Wawel Auth skin lookup failed for " + name + ": " + e.getMessage());
            return null;
        }
    }

    /** Whether Wawel Auth picks the skin providers for the players in this server entry's player list. */
    public static boolean picksServerSkins(ServerData serverData) {
        return PlayerSkins.picksServerSkins(serverData);
    }

    /** A skin for a player in a server entry's player list. Null while looked up or for no or a default skin. */
    public static ResourceLocation getServerListSkin(ServerData serverData, UUID id, String name) {
        return id == null ? null : PlayerSkins.serverListPlayer(serverData, new GameProfile(id, name));
    }

    public static void drawFace(ResourceLocation resourceLocation, float xPos, float yPos, float alpha) {
        WawelFaceRendererClient.drawFace(resourceLocation, xPos, yPos, alpha);
    }
}
