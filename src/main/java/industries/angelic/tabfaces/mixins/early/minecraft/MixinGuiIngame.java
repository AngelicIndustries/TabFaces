package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.Team;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.ClientUtil;
import industries.angelic.tabfaces.util.InlineFaces;

@SuppressWarnings("unused")
@Mixin(GuiIngame.class)
public abstract class MixinGuiIngame {

    /** Makes room for the face, both where the sidebar measures its lines and where it draws them. */
    @WrapOperation(
        method = "func_96136_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/scoreboard/ScorePlayerTeam;formatPlayerName(Lnet/minecraft/scoreboard/Team;Ljava/lang/String;)Ljava/lang/String;"))
    private String tabfaces$makeRoom(Team team, String name, Operation<String> original) {
        String text = original.call(team, name);
        return Config.enableFacesInSidebar && ClientUtil.isInTabList(name) ? InlineFaces.SPACE + text : text;
    }

    @WrapOperation(
        method = "func_96136_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I",
            ordinal = 0))
    private int tabfaces$drawFace(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original,
        @Local(ordinal = 0) Score score) {
        int end = original.call(font, text, x, y, color);
        // The text's own alpha is close to none, and only shows since blending is off
        if (Config.enableFacesInSidebar && ClientUtil.isInTabList(score.getPlayerName())) {
            ClientUtil.drawPlayerFace(score.getPlayerName(), x, y, 1.0F);
        }
        return end;
    }
}
