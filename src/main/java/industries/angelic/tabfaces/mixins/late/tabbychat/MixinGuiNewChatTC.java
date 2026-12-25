package industries.angelic.tabfaces.mixins.late.tabbychat;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.llamalad7.mixinextras.sugar.Local;

import acs.tabbychat.core.GuiNewChatTC;
import acs.tabbychat.core.TCChatLine;
import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.MessageFaces;

@SuppressWarnings("unused")
@Mixin(GuiNewChatTC.class)
public abstract class MixinGuiNewChatTC {

    @Redirect(
        method = "drawChat",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I"))
    private int injectedDrawStringWithFace(FontRenderer fontRenderer, String text, int x, int y, int color,
        @Local List<TCChatLine> msgList, @Local(ordinal = 7) int i, @Local(ordinal = 11) int textOpacity,
        @Local(ordinal = 8) int yOrigin) {

        TCChatLine currentChatLine = msgList.get(i);

        if (Config.enableFacesInTabbyChat && currentChatLine != null) {
            Integer endX = MessageFaces.drawLine(
                text,
                currentChatLine.getChatComponent(),
                x,
                y,
                color,
                Config.faceXOffsetTabbyChat,
                (part, partX) -> fontRenderer.drawStringWithShadow(part, partX, y, color));
            if (endX != null) {
                return endX;
            }
        }
        return fontRenderer.drawStringWithShadow(text, x, y, color);
    }

    @ModifyVariable(
        method = "func_146236_a",
        at = @At(
            value = "INVOKE",
            target = "Lacs/tabbychat/core/TCChatLine;getChatComponentWithTimestamp()Lnet/minecraft/util/IChatComponent;",
            remap = false),
        ordinal = 2)
    private int skipFacesUnderMouse(int mouseX, @Local TCChatLine chatLine) {
        return Config.enableFacesInTabbyChat
            ? MessageFaces.removeFaces(mouseX, chatLine.getChatComponentWithTimestamp())
            : mouseX;
    }
}
