package industries.angelic.tabfaces.mixins.late.serverutilities;

import java.util.List;

import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.tabfaces.compat.serverutilities.LeaderboardFaces;
import serverutils.client.gui.GuiLeaderboard;
import serverutils.data.LeaderboardValue;

@SuppressWarnings("unused")
@Mixin(value = GuiLeaderboard.class, remap = false)
public abstract class MixinGuiLeaderboard {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void tabfaces$findPlayers(IChatComponent title, List<LeaderboardValue> leaderboard, CallbackInfo ci) {
        LeaderboardFaces.findPlayers(leaderboard);
    }
}
