package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.client.network.NetHandlerLoginClient;
import net.minecraft.network.login.server.S02PacketLoginSuccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.tabfaces.TabFaces;

@SuppressWarnings("unused")
@Mixin(NetHandlerLoginClient.class)
public abstract class MixinNetHandlerLoginClient {

    @Inject(method = "handleLoginSuccess", at = @At("HEAD"))
    private void tabfaces$captureLoginProfile(S02PacketLoginSuccess packetIn, CallbackInfo ci) {
        TabFaces.varInstanceClient.clientRegistry
            .onLoginProfile(((AccessorS02PacketLoginSuccess) packetIn).tabfaces$getProfile());
    }
}
