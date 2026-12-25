package industries.angelic.tabfaces.mixins.late.serverutilities;

import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.tabfaces.util.MessageFaces;
import serverutils.client.NotificationHandler;

@SuppressWarnings("unused")
@Mixin(NotificationHandler.class)
public abstract class MixinNotificationHandler {

    // These go to the chat without Forge's event for received messages
    @ModifyArg(
        method = "onNotify",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;addChatMessage(Lnet/minecraft/util/IChatComponent;)V",
            remap = true),
        remap = false)
    private static IChatComponent tabfaces$markNames(IChatComponent message) {
        return MessageFaces.markNames(message);
    }
}
