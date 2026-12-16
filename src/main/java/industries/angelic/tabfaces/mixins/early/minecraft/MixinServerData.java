package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.client.multiplayer.ServerData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.access.IMixinServerData;

@Mixin(ServerData.class)
public abstract class MixinServerData implements IMixinServerData {

    @Unique
    private volatile GameProfile[] tabfaces$sampleProfiles;

    @Override
    public GameProfile[] tabfaces$getSampleProfiles() {
        return tabfaces$sampleProfiles;
    }

    @Override
    public void tabfaces$setSampleProfiles(GameProfile[] profiles) {
        tabfaces$sampleProfiles = profiles;
    }
}
