package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.client.gui.FontRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.tabfaces.util.InlineFaces;

// Before mods that replace the font renderer, such as Angelica
@SuppressWarnings("unused")
@Mixin(value = FontRenderer.class, priority = 500)
public abstract class MixinFontRenderer {

    @ModifyVariable(method = "drawString(Ljava/lang/String;IIIZ)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String tabfaces$drawInlineFaces(String text, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int color) {
        return InlineFaces.draw((FontRenderer) (Object) this, text, x, y, color);
    }
}
