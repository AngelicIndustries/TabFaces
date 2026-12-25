package industries.angelic.tabfaces.mixins.early.minecraft;

import java.util.List;

import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;
import industries.angelic.tabfaces.util.ClientUtil;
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

    private int drawFaceAndText(FontRenderer fontRenderer, int x, int y, int color, List<IChatComponent> siblings,
        int start, int nameIndex, int end) {
        StringBuilder prefix = new StringBuilder();
        for (int j = 0; j < start; ++j) {
            prefix.append(
                siblings.get(j)
                    .getFormattedText());
        }

        StringBuilder nameAndRest = new StringBuilder();
        for (int j = start; j < siblings.size(); ++j) {
            nameAndRest.append(
                siblings.get(j)
                    .getFormattedText());
        }

        int xCursor = x;
        if (prefix.length() > 0) {
            xCursor += fontRenderer.drawStringWithShadow(prefix.toString(), xCursor, y, color) - 1;
        }

        String rawName = siblings.get(nameIndex)
            .getUnformattedText()
            .replaceAll("(?i)§[0-9A-FK-OR]", "")
            .trim();

        ResourceLocation rl = TabFaces.varInstanceClient.clientRegistry.getTabMenuResourceLocation(rawName, false, -1);

        if (rl != null) {
            float alpha = (float) (color >> 24 & 255) / 255.0F;
            ClientUtil.drawPlayerFace(rl, xCursor + Config.faceXOffset, y - 0.5f, alpha);
            xCursor += 11;
        }

        return fontRenderer.drawStringWithShadow(nameAndRest.toString(), xCursor, y, color);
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

            List<IChatComponent> siblings = currentChatLine.func_151461_a()
                .getSiblings();
            if (siblings.size() > 2) {
                String detectedName = ClientUtil.findUsernameInClickEvents(currentChatLine.func_151461_a());
                for (int s = 0; s < siblings.size() - 2; ++s) {
                    if (siblings.get(s)
                        .getUnformattedText()
                        .equals("<")) {
                        int end = -1;
                        for (int i = s + 1; i < siblings.size(); ++i) {
                            if (siblings.get(i)
                                .getUnformattedText()
                                .startsWith(">")) {
                                end = i;
                                break;
                            }
                        }

                        if (end != -1) {
                            StringBuilder prefix = new StringBuilder();
                            for (int j = 0; j < s; ++j) {
                                prefix.append(
                                    siblings.get(j)
                                        .getFormattedText());
                            }

                            StringBuilder nameAndRest = new StringBuilder();
                            for (int j = s; j < siblings.size(); ++j) {
                                nameAndRest.append(
                                    siblings.get(j)
                                        .getFormattedText());
                            }

                            int xCursor = x;
                            if (prefix.length() > 0) {
                                xCursor += original.call(fontRenderer, prefix.toString(), xCursor, y, color) - 1;
                            }

                            StringBuilder tokenBuilder = new StringBuilder();
                            for (int j = s + 1; j < end; ++j) {
                                tokenBuilder.append(
                                    siblings.get(j)
                                        .getUnformattedText())
                                    .append(" ");
                            }
                            String cleaned = tokenBuilder.toString()
                                .trim()
                                .replaceAll("(?i)§[0-9A-FK-OR]", "");

                            ResourceLocation rl = TabFaces.varInstanceClient.clientRegistry
                                .getTabMenuResourceLocation(detectedName == null ? cleaned : detectedName, false, -1);
                            if (rl != null) {
                                float alpha = (float) (color >> 24 & 255) / 255.0F;
                                ClientUtil.drawPlayerFace(rl, xCursor + Config.faceXOffset, y - 0.5f, alpha);
                                xCursor += 11;
                            }

                            return original.call(fontRenderer, nameAndRest.toString(), xCursor, y, color);
                        }
                    }

                }

                if (detectedName != null) {
                    int bracketStart = text.indexOf('<');
                    if (bracketStart >= 0) {
                        String prefix = text.substring(0, bracketStart);
                        String remainder = text.substring(bracketStart);
                        int xCursor = x;
                        if (!prefix.isEmpty()) {
                            xCursor += original.call(fontRenderer, prefix, xCursor, y, color) - 1;
                        }

                        ResourceLocation rl = TabFaces.varInstanceClient.clientRegistry
                            .getTabMenuResourceLocation(detectedName, false, -1);
                        if (rl != null) {
                            float alpha = (float) (color >> 24 & 255) / 255.0F;
                            ClientUtil.drawPlayerFace(rl, xCursor + Config.faceXOffset, y - 0.5f, alpha);
                            xCursor += 11;
                        }

                        return original.call(fontRenderer, remainder, xCursor, y, color);
                    }
                }
            }
        }
        return original.call(fontRenderer, text, x, y, color);
    }
}
