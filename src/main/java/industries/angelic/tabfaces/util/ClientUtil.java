package industries.angelic.tabfaces.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import cpw.mods.fml.common.FMLCommonHandler;
import industries.angelic.tabfaces.TabFaces;
import industries.angelic.tabfaces.access.IMixinGui;
import industries.angelic.tabfaces.access.IMixinGuiScreen;
import industries.angelic.tabfaces.compat.LoadedMods;
import industries.angelic.tabfaces.compat.angellib.AngelLibCompat;
import industries.angelic.tabfaces.compat.wawelauth.WawelAuthCompat;
import industries.angelic.tabfaces.registries.ClientRegistry;
import industries.angelic.tabfaces.varinstances.VarInstanceClient;

public class ClientUtil {

    private static final String CHAT_MSG_COMMAND_PREFIX = "/msg ";

    public static FontRenderer fontRenderer = null;
    public static int faceWidth = 10;
    public static int serverGuiTTL = 30;
    public static final Minecraft minecraftInstance = Minecraft.getMinecraft();

    public static boolean onServer() {
        Minecraft mc = Minecraft.getMinecraft();
        return !mc.isSingleplayer() && !mc.isIntegratedServerRunning() && mc.thePlayer != null;
    }

    public static boolean isOp(EntityPlayerMP entityPlayerMP) {
        // func_152596_g: canSendCommands
        return FMLCommonHandler.instance()
            .getMinecraftServerInstance()
            .getConfigurationManager()
            .func_152596_g(entityPlayerMP.getGameProfile());
    }

    public static String findUsernameInClickEvents(IChatComponent component) {
        if (component == null) {
            return null;
        }

        for (Object partObj : component) {
            IChatComponent part = (IChatComponent) partObj;
            if (part == null || part.getChatStyle() == null) {
                continue;
            }

            ClickEvent clickEvent = part.getChatStyle()
                .getChatClickEvent();
            if (clickEvent == null || clickEvent.getValue() == null) {
                continue;
            }

            String value = clickEvent.getValue();
            if (value.startsWith(CHAT_MSG_COMMAND_PREFIX)) {
                String name = value.substring(CHAT_MSG_COMMAND_PREFIX.length())
                    .trim()
                    .replaceAll("(?i)§[0-9A-FK-OR]", "");
                if (!name.isEmpty()) {
                    return name;
                }
            }
        }

        return null;
    }

    public static void drawHoveringTextWithFaces(GuiScreen screen, List<String> textLines, int x, int y,
        ServerData serverData) {
        if (!textLines.isEmpty()) {
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            int boxWidth = 0;

            for (String line : textLines) {
                int tmpWidth = fontRenderer.getStringWidth(line);

                if (tmpWidth > boxWidth) {
                    boxWidth = tmpWidth;
                }
            }

            int boxOffsetX = x + 12;
            int boxOffsetY = y - 12;
            int i1 = 8;

            if (textLines.size() > 1) {
                i1 += 2 + (textLines.size() - 1) * 10;
            }

            if (boxOffsetX + boxWidth > screen.width) {
                boxOffsetX -= 28 + boxWidth;
            }

            if (boxOffsetY + i1 + 6 > screen.height) {
                boxOffsetY = screen.height - i1 - 6;
            }

            for (String line : textLines) {
                ResourceLocation rl = resolveServerTooltipFace(line, serverData, true, serverGuiTTL);
                boolean hasFace;
                if (LoadedMods.wawelAuthLoaded && serverData != null) {
                    hasFace = rl != null && !WawelAuthCompat.isPlaceholder(rl);
                } else {
                    ClientRegistry.Data data = TabFaces.varInstanceClient.clientRegistry.getByDisplayName(line);
                    hasFace = data != null && data.hasRealSkin();
                }
                if (hasFace) {
                    int tmpWidth = fontRenderer.getStringWidth(line) + faceWidth;
                    if (tmpWidth > boxWidth) {
                        boxWidth = tmpWidth;
                    }
                }
            }

            ((IMixinGui) screen).tabfaces$setZLevel(300.0F);
            ((IMixinGuiScreen) screen).getItemRender().zLevel = 300.0F;
            int outerBorderColor = -267386864;
            /* outer border */
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 3,
                boxOffsetY - 4,
                boxOffsetX + boxWidth + 3,
                boxOffsetY - 3,
                outerBorderColor,
                outerBorderColor); // top
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 3,
                boxOffsetY + i1 + 3,
                boxOffsetX + boxWidth + 3,
                boxOffsetY + i1 + 4,
                outerBorderColor,
                outerBorderColor); // bottom
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 4,
                boxOffsetY - 3,
                boxOffsetX - 3,
                boxOffsetY + i1 + 3,
                outerBorderColor,
                outerBorderColor); // left
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX + boxWidth + 3,
                boxOffsetY - 3,
                boxOffsetX + boxWidth + 4,
                boxOffsetY + i1 + 3,
                outerBorderColor,
                outerBorderColor); // right
            /* Inner box */
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 3,
                boxOffsetY - 3,
                boxOffsetX + boxWidth + 3,
                boxOffsetY + i1 + 3,
                outerBorderColor,
                outerBorderColor);
            int innerBorderColor = 1347420415;
            int l1 = (innerBorderColor & 16711422) >> 1 | innerBorderColor & -16777216;
            /* inner border */
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 3,
                boxOffsetY - 3 + 1,
                boxOffsetX - 3 + 1,
                boxOffsetY + i1 + 3 - 1,
                innerBorderColor,
                l1); // left
            // border
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX + boxWidth + 2,
                boxOffsetY - 3 + 1,
                boxOffsetX + boxWidth + 3,
                boxOffsetY + i1 + 3 - 1,
                innerBorderColor,
                l1); // right border
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 3,
                boxOffsetY - 3,
                boxOffsetX + boxWidth + 3,
                boxOffsetY - 3 + 1,
                innerBorderColor,
                innerBorderColor); // upper
            // border
            ((IMixinGui) screen).tabfaces$drawGradientRect(
                boxOffsetX - 3,
                boxOffsetY + i1 + 2,
                boxOffsetX + boxWidth + 3,
                boxOffsetY + i1 + 3,
                l1,
                l1); // bottom
            // border

            for (int i2 = 0; i2 < textLines.size(); ++i2) {
                String s1 = textLines.get(i2);
                ResourceLocation rl = resolveServerTooltipFace(s1, serverData, true, serverGuiTTL);

                boolean showFace;
                if (LoadedMods.wawelAuthLoaded && serverData != null) {
                    showFace = rl != null && !WawelAuthCompat.isPlaceholder(rl);
                } else {
                    ClientRegistry.Data data = TabFaces.varInstanceClient.clientRegistry.getByDisplayName(s1);
                    showFace = data != null && data.hasRealSkin();
                }

                if (!showFace) {
                    rl = null;
                    fontRenderer.drawStringWithShadow(s1, boxOffsetX, boxOffsetY, -1);
                } else {
                    fontRenderer.drawStringWithShadow(s1, boxOffsetX + faceWidth, boxOffsetY, -1);
                }

                if (rl != null) {
                    drawPlayerFace(rl, boxOffsetX, boxOffsetY, 1.0f);
                }

                if (i2 == 0) {
                    boxOffsetY += 2;
                }

                boxOffsetY += 10;
            }

            ((IMixinGui) screen).tabfaces$setZLevel(0.0F);
            ((IMixinGuiScreen) screen).getItemRender().zLevel = 0.0F;
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            RenderHelper.enableStandardItemLighting();
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        }
    }

    /**
     * Resolve a face for the server selection tooltip.
     * When WawelAuth is loaded, delegates to WawelAuthCompat.getSkinForServerTooltip.
     * Otherwise falls back to the standard ClientRegistry path.
     */
    private static ResourceLocation resolveServerTooltipFace(String displayName, ServerData serverData,
        boolean removeAfterTTL, int ttl) {
        return TabFaces.varInstanceClient.clientRegistry
            .getServerMenuResourceLocation(displayName, serverData, removeAfterTTL, ttl);
    }

    public static void drawPlayerFace(String displayName, int xPos, int yPos, float alpha) {
        ResourceLocation rl = TabFaces.varInstanceClient.clientRegistry
            .getTabMenuResourceLocation(displayName, false, -1);
        if (rl != null) {
            drawPlayerFace(rl, xPos, yPos, alpha);
        }
    }

    public static void drawPlayerFace(ResourceLocation rl, float xPos, float yPos, float alpha) {
        if (rl != null) {
            if (LoadedMods.wawelAuthLoaded) {
                WawelAuthCompat.drawFace(rl, xPos, yPos, alpha);
                return;
            }
            if (LoadedMods.angelLibLoaded) {
                AngelLibCompat.drawFace(rl, xPos, yPos, alpha);
                return;
            }
            VarInstanceClient.minecraftRef.getTextureManager()
                .bindTexture(rl);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            if (Util.useNewSkinFormat()) {
                // Draw base face: (8, 8) to (16, 16)
                drawTexFloat(xPos, yPos, 8, 8, 8, 8, 8, 8, 64.0F, 64.0F);

                // Draw overlay (hat layer): (40, 8) to (48, 16)
                // Render it with alpha so it looks like a layer

                GL11.glEnable(GL11.GL_ALPHA_TEST);
                drawTexFloat(xPos, yPos, 40, 8, 8, 8, 8, 8, 64.0F, 64.0F);
            } else {
                // int x, int y, float u, float v, int uWidth, int vHeight, int width, int height, float
                // tileWidth, float tileHeight
                drawTexFloat(xPos, yPos, 8, 14, 8, 18, 8, 8, 64.0F, 64.0F);
            }
        }
    }

    public static void drawTexFloat(float x, float y, float u, float v, int uWidth, int vHeight, int width, int height,
        float tileWidth, float tileHeight) {
        float f4 = 1.0F / tileWidth;
        float f5 = 1.0F / tileHeight;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, u * f4, (v + (float) vHeight) * f5);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, (u + (float) uWidth) * f4, (v + (float) vHeight) * f5);
        tessellator.addVertexWithUV(x + width, y, 0.0D, (u + (float) uWidth) * f4, v * f5);
        tessellator.addVertexWithUV(x, y, 0.0D, u * f4, v * f5);
        tessellator.draw();
    }

    public static class OfflineTextureObject extends AbstractTexture {

        private final BufferedImage image;

        public OfflineTextureObject(BufferedImage image) {
            this.image = image;
        }

        public BufferedImage getImage() {
            return this.image;
        }

        public void loadTexture(IResourceManager arg0) {
            deleteGlTexture();
            TextureUtil.uploadTextureImageAllocate(getGlTextureId(), this.image, false, false);
        }
    }

    public static void loadTexture(BufferedImage bufferedImage, ResourceLocation resourceLocation) {
        if (bufferedImage == null || resourceLocation == null) {
            TabFaces.error("Error loading texture!");
        } else {
            OfflineTextureObject offlineTextureObject = new OfflineTextureObject(bufferedImage);
            Minecraft.getMinecraft()
                .getTextureManager()
                .loadTexture(resourceLocation, offlineTextureObject);
        }
    }

    public static BufferedImage resourceLocationToBufferedImage(ResourceLocation rl) {
        try {
            return ImageIO.read(new File(rl.getResourcePath()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static BufferedImage bufferedImageFromBytes(byte[] bytes) {
        InputStream is = new ByteArrayInputStream(bytes);
        try {
            return ImageIO.read(is);
        } catch (IOException e) {
            TabFaces.error("Failed to read skin bytes into bufferedimage");
            e.printStackTrace();
            return null;
        }
    }

    public static ResourceLocation loadSkinFromBytes(byte[] skinBytes, String displayName) {
        if (skinBytes == null || skinBytes.length == 0) {
            TabFaces.error("Invalid skinBytes");
            return null;
        }
        if (displayName == null || displayName.length() == 0) {
            TabFaces.error("Invalid displayName");
        }
        BufferedImage im = bufferedImageFromBytes(skinBytes);
        if (im == null) {
            TabFaces.error("Failed to load skin from bytes, im null");
            return null;
        }
        /*
         * if (im.getHeight() == 64) {
         * im = new LegacyConversion().convert(im);
         * }
         */
        ResourceLocation rl = new ResourceLocation("Tabfaceslol", "tabfaces/" + displayName);
        loadTexture(im, rl);
        return rl;
    }
}
