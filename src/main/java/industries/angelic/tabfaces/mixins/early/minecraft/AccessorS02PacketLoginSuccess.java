package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.network.login.server.S02PacketLoginSuccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.authlib.GameProfile;

@Mixin(S02PacketLoginSuccess.class)
public interface AccessorS02PacketLoginSuccess {

    @Accessor("field_149602_a")
    GameProfile tabfaces$getProfile();
}
