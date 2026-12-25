package industries.angelic.tabfaces.util;

import java.util.UUID;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;

import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;
import industries.angelic.tabfaces.compat.LoadedMods;
import industries.angelic.tabfaces.varinstances.VarInstanceClient;

public class Util {

    private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static GameProfileRepository profileRepository;

    public static boolean isServer() {
        return FMLCommonHandler.instance()
            .getSide() == Side.SERVER;
    }

    /** Reads an id with or without its dashes, or returns null if it isn't one. */
    public static UUID parseUuid(String text) {
        String digits = text.replaceAll("[-_]", "");
        if (!digits.matches("[0-9a-fA-F]{32}")) {
            return null;
        }
        return new UUID(
            Long.parseUnsignedLong(digits.substring(0, 16), 16),
            Long.parseUnsignedLong(digits.substring(16), 16));
    }

    /* This function should be called from a thread, as it makes a sync network call */
    public static GameProfile getFullProfile(UUID id, String displayName) {
        if (id == null) {
            TabFaces.warn("Cannot resolve profile for " + displayName + ": UUID is null");
            return null;
        }
        GameProfile profile = new GameProfile(id, displayName);
        try {
            return VarInstanceClient.sessionService.fillProfileProperties(profile, true);
        } catch (Exception e) {
            TabFaces.error("Failed to get profile for " + displayName + ":" + id.toString());
        }
        return null;
    }

    public static boolean isPlayerName(String name) {
        return name != null && PLAYER_NAME.matcher(name)
            .matches();
    }

    /**
     * The profile behind a player name, from the game's profile repository as vanilla looks names up, or null when no
     * one has the name. Throws when the lookup fails. Makes a sync network call, so call it from a thread.
     */
    public static GameProfile findProfileByName(String name) {
        final GameProfile[] found = new GameProfile[1];
        final Exception[] failure = new Exception[1];
        getProfileRepository().findProfilesByNames(new String[] { name }, Agent.MINECRAFT, new ProfileLookupCallback() {

            @Override
            public void onProfileLookupSucceeded(GameProfile profile) {
                found[0] = profile;
            }

            @Override
            public void onProfileLookupFailed(GameProfile profile, Exception exception) {
                if (!(exception instanceof ProfileNotFoundException)) {
                    failure[0] = exception;
                }
            }
        });
        if (found[0] == null && failure[0] != null) {
            throw new RuntimeException(failure[0]);
        }
        return found[0];
    }

    private static synchronized GameProfileRepository getProfileRepository() {
        if (profileRepository == null) {
            profileRepository = new YggdrasilAuthenticationService(
                Minecraft.getMinecraft()
                    .getProxy(),
                UUID.randomUUID()
                    .toString()).createProfileRepository();
        }
        return profileRepository;
    }

    public static boolean useNewSkinFormat() {
        return LoadedMods.skinPortLoaded || LoadedMods.simpleSkinBackportLoaded
            || LoadedMods.wawelAuthLoaded
            || Config.forceNewSkinCompat;
    }
}
