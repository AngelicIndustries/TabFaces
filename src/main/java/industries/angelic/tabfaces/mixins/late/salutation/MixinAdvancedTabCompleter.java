package industries.angelic.tabfaces.mixins.late.salutation;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.ClientUtil;
import speiger.src.salutation.client.gui.chat.AdvancedTabCompleter;
import speiger.src.salutation.client.gui.chat.TabCompleter;

@SuppressWarnings("unused")
@Mixin(value = AdvancedTabCompleter.class, remap = false)
public abstract class MixinAdvancedTabCompleter extends TabCompleter {

    @Unique
    private static final int tabfaces$FACE_WIDTH = 10;

    private MixinAdvancedTabCompleter(GuiTextField textField, boolean hasTargetBlock) {
        super(textField, hasTargetBlock);
    }

    // Players among the suggestions, empty if the list gets no faces
    @Inject(method = "render", at = @At("HEAD"))
    private void tabfaces$findPlayers(int mouseX, int mouseY, FontRenderer font, CallbackInfo ci,
        @Share("players") LocalRef<Set<String>> players) {
        players.set(Collections.emptySet());
        Minecraft mc = Minecraft.getMinecraft();
        if (!Config.enableFacesInSalutation || this.completions.isEmpty() || mc.thePlayer == null) {
            return;
        }
        Set<String> found = new HashSet<>();
        for (Object info : mc.thePlayer.sendQueue.playerInfoList) {
            found.add(((GuiPlayerInfo) info).name);
        }
        found.retainAll(new HashSet<>(this.completions));
        players.set(found);
    }

    // The second one measures the suggestions, for the box, the hovered row and clicks
    @WrapOperation(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I",
            ordinal = 1,
            remap = true))
    private int tabfaces$widenList(FontRenderer font, String text, Operation<Integer> original,
        @Share("players") LocalRef<Set<String>> players) {
        int width = original.call(font, text);
        return players.get()
            .isEmpty() ? width : width + tabfaces$FACE_WIDTH;
    }

    // Every row moves over, so that names stay aligned with suggestions like @a
    @WrapOperation(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I",
            remap = true))
    private int tabfaces$drawFace(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original,
        @Share("players") LocalRef<Set<String>> players) {
        if (players.get()
            .isEmpty()) {
            return original.call(font, text, x, y, color);
        }
        if (players.get()
            .contains(text)) {
            ClientUtil.drawPlayerFace(text, x, y, 1.0F);
        }
        return original.call(font, text, x + tabfaces$FACE_WIDTH, y, color);
    }
}
