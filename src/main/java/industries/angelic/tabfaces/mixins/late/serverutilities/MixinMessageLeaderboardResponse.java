package industries.angelic.tabfaces.mixins.late.serverutilities;

import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.tabfaces.compat.serverutilities.LeaderboardIds;
import serverutils.data.Leaderboard;
import serverutils.lib.data.ForgePlayer;
import serverutils.net.MessageLeaderboardResponse;

@SuppressWarnings("unused")
@Mixin(value = MessageLeaderboardResponse.class, remap = false)
public abstract class MixinMessageLeaderboardResponse {

    @WrapOperation(
        method = "<init>(Lnet/minecraft/entity/player/EntityPlayerMP;Lserverutils/data/Leaderboard;)V",
        at = @At(
            value = "INVOKE",
            target = "Lserverutils/data/Leaderboard;createValue(Lserverutils/lib/data/ForgePlayer;)Lnet/minecraft/util/IChatComponent;"))
    private IChatComponent tabfaces$addPlayerId(Leaderboard leaderboard, ForgePlayer player,
        Operation<IChatComponent> original) {
        return LeaderboardIds.write(original.call(leaderboard, player), player.getId());
    }
}
