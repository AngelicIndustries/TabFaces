package industries.angelic.tabfaces.mixins.late.serverutilities;

import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.InlineFaces;
import industries.angelic.tabfaces.util.Util;
import serverutils.client.gui.ranks.RankInst;
import serverutils.lib.gui.Theme;

@SuppressWarnings("unused")
@Mixin(targets = "serverutils.client.gui.ranks.GuiPlayerRanks$PlayerEntry", remap = false)
public abstract class MixinPlayerEntry {

    @Shadow
    @Final
    private RankInst playerRank;

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lserverutils/lib/gui/Theme;getStringWidth(Ljava/lang/String;)I",
            ordinal = 0))
    private int tabfaces$widenName(Theme theme, String name, Operation<Integer> original,
        @Local(argsOnly = true) RankInst rank) {
        return original.call(theme, tabfaces$addFace(rank, name));
    }

    @WrapOperation(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lserverutils/lib/gui/Theme;drawString(Ljava/lang/String;III)I",
            ordinal = 0))
    private int tabfaces$drawFace(Theme theme, String name, int x, int y, int flags, Operation<Integer> original) {
        return original.call(theme, tabfaces$addFace(this.playerRank, name), x, y, flags);
    }

    // A player's own rank has their id
    @Unique
    private static String tabfaces$addFace(RankInst rank, String name) {
        UUID id = Config.enableFacesInServerUtilities ? Util.parseUuid(rank.getId()) : null;
        return id == null ? name : InlineFaces.before(new GameProfile(id, name), name);
    }
}
