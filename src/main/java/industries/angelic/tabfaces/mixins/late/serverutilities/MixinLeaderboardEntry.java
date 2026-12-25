package industries.angelic.tabfaces.mixins.late.serverutilities;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.tabfaces.compat.serverutilities.LeaderboardFaces;
import serverutils.data.LeaderboardValue;
import serverutils.lib.gui.Theme;

// The rank, the name and the value, in that order
@SuppressWarnings("unused")
@Mixin(targets = "serverutils.client.gui.GuiLeaderboard$LeaderboardEntry", remap = false)
public abstract class MixinLeaderboardEntry {

    @Shadow
    @Final
    private LeaderboardValue value;

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lserverutils/lib/gui/Theme;getStringWidth(Ljava/lang/String;)I",
            ordinal = 1))
    private int tabfaces$widenName(Theme theme, String name, Operation<Integer> original,
        @Local(argsOnly = true) LeaderboardValue row) {
        return original.call(theme, LeaderboardFaces.addFace(row, name));
    }

    @WrapOperation(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lserverutils/lib/gui/Theme;drawString(Ljava/lang/String;III)I",
            ordinal = 1))
    private int tabfaces$drawFace(Theme theme, String name, int x, int y, int flags, Operation<Integer> original) {
        return original.call(theme, LeaderboardFaces.addFace(this.value, name), x, y, flags);
    }
}
