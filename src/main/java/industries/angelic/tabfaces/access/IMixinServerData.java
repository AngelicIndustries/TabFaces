package industries.angelic.tabfaces.access;

import com.mojang.authlib.GameProfile;

public interface IMixinServerData {

    /** The player sample of this server's last ping, as its player list tooltip shows it, or null. */
    GameProfile[] tabfaces$getSampleProfiles();

    void tabfaces$setSampleProfiles(GameProfile[] profiles);
}
