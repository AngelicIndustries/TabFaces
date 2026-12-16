package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.OldServerPinger;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetworkManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.tabfaces.access.IMixinServerPingHandler;

@SuppressWarnings("unused")
@Mixin(OldServerPinger.class)
public abstract class MixinOldServerPinger {

    // Tells the ping's status handler which server entry it answers for, so the player sample can go on the entry
    @WrapOperation(
        method = "func_147224_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/NetworkManager;setNetHandler(Lnet/minecraft/network/INetHandler;)V"))
    private void tabfaces$tagHandler(NetworkManager networkManager, INetHandler handler, Operation<Void> original,
        @Local(argsOnly = true) ServerData serverData) {
        if (handler instanceof IMixinServerPingHandler) {
            ((IMixinServerPingHandler) handler).tabfaces$setServerData(serverData);
        }
        original.call(networkManager, handler);
    }
}
