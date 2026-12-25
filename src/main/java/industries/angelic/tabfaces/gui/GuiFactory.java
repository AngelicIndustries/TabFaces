package industries.angelic.tabfaces.gui;

import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.ConfigElement;

import com.google.common.collect.Lists;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiConfig;
import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;

@SuppressWarnings("unused")
public class GuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraftInstance) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigGui.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class ConfigGui extends GuiConfig {

        public ConfigGui(GuiScreen parentScreen) {
            super(
                parentScreen,
                // GTNHLib sorts the list, so it has to be mutable
                Lists.newArrayList(
                    new ConfigElement(
                        Config.getRawConfig()
                            .getCategory(Config.Categories.general)),
                    new ConfigElement(
                        Config.getRawConfig()
                            .getCategory(Config.Categories.tabmenu)),
                    new ConfigElement(
                        Config.getRawConfig()
                            .getCategory(Config.Categories.chat)),
                    new ConfigElement(
                        Config.getRawConfig()
                            .getCategory(Config.Categories.servermenu)),
                    new ConfigElement(
                        Config.getRawConfig()
                            .getCategory(Config.Categories.teams)),
                    new ConfigElement(
                        Config.getRawConfig()
                            .getCategory(Config.Categories.debug))),
                TabFaces.MODID,
                TabFaces.MODID,
                false,
                false,
                I18n.format("tabfaces.configgui.title"));
        }

        @Override
        public void initGui() {
            // You can add buttons and initialize fields here
            super.initGui();
            TabFaces.debug("Initializing config gui");
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            // You can do things like create animations, draw additional elements, etc. here
            super.drawScreen(mouseX, mouseY, partialTicks);
        }

        @Override
        protected void actionPerformed(GuiButton b) {
            TabFaces.debug("Config button id " + b.id + " pressed");
            super.actionPerformed(b);
            /* "Done" button */
            if (b.id == 2000) {
                /* Syncing config */
                TabFaces.debug("Saving config");
                Config.getRawConfig()
                    .save();
                Config.loadConfig(TabFaces.confFile);
            }
        }
    }
}
