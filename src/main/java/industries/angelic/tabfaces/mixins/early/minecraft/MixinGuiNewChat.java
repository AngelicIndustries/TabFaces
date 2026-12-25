package industries.angelic.tabfaces.mixins.early.minecraft;

import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiNewChat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.MessageFaces;

@SuppressWarnings("unused")
@Mixin(GuiNewChat.class)
public abstract class MixinGuiNewChat {

    @Inject(
        method = "drawChat(I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I"))
    private void captureChatLine(CallbackInfo ci, @Local ChatLine chatLine,
        @Share("chatLine") LocalRef<ChatLine> chatLineRef) {
        chatLineRef.set(chatLine);
    }

    // WrapOperation rather than Redirect so it chains with other mods drawing chat lines, like Minemoticon
    @WrapOperation(
        method = "drawChat(I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I"))
    private int wrapDrawStringWithShadow(FontRenderer fontRenderer, String text, int x, int y, int color,
        Operation<Integer> original, @Share("chatLine") LocalRef<ChatLine> chatLineRef) {
        ChatLine currentChatLine = chatLineRef.get();

        if (Config.enableFacesInChat && currentChatLine != null) {
            Integer endX = MessageFaces.drawLine(
                text,
                currentChatLine.func_151461_a(),
                x,
                y,
                color,
                Config.faceXOffset,
                (part, partX) -> original.call(fontRenderer, part, partX, y, color));
            if (endX != null) {
                return endX;
            }
        }
        return original.call(fontRenderer, text, x, y, color);
    }

    @ModifyVariable(
        method = "func_146236_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/ChatLine;func_151461_a()Lnet/minecraft/util/IChatComponent;"),
        ordinal = 3)
    private int skipFacesUnderMouse(int mouseX, @Local ChatLine chatLine) {
        return Config.enableFacesInChat ? MessageFaces.removeFaces(mouseX, chatLine.func_151461_a()) : mouseX;
    }
}
