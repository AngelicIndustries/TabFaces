package industries.angelic.tabfaces.mixins.late.serverutilities;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.tabfaces.util.PlayerNames;
import serverutils.handlers.ServerUtilitiesServerEventHandler;

@SuppressWarnings("unused")
@Mixin(value = ServerUtilitiesServerEventHandler.class, remap = false)
public abstract class MixinServerUtilitiesServerEventHandler {

    /** AFK messages only have the display name, which can be a nickname. */
    @WrapOperation(
        method = "onServerTick",
        at = @At(
            value = "INVOKE",
            target = "Lserverutils/lib/util/StringUtils;color(Ljava/lang/String;Lnet/minecraft/util/EnumChatFormatting;[Ljava/lang/Object;)Lnet/minecraft/util/IChatComponent;"))
    private static IChatComponent tabfaces$sayWhoIsAfk(String key, EnumChatFormatting color, Object[] args,
        Operation<IChatComponent> original, @Local(ordinal = 1) EntityPlayerMP player) {
        if (key.startsWith("permission.serverutilities.afk.timer.") && args.length == 1 && args[0] instanceof String) {
            args = new Object[] { PlayerNames.component((String) args[0], player.getCommandSenderName()) };
        }
        return original.call(key, color, args);
    }
}
