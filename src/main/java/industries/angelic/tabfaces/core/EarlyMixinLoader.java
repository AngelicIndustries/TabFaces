package industries.angelic.tabfaces.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;

import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

@SuppressWarnings("unused")
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class EarlyMixinLoader implements IEarlyMixinLoader, IFMLLoadingPlugin {

    @Override
    public String getMixinConfig() {
        return "mixins.tabfaces.early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        final List<String> mixins = new ArrayList<>();
        if (FMLLaunchHandler.side()
            .isClient()) {
            mixins.add("minecraft.MixinGuiMultiplayer");
            mixins.add("minecraft.MixinOldServerPingerINetHandlerStatusClient");
            mixins.add("minecraft.MixinOldServerPinger");
            mixins.add("minecraft.MixinServerData");
            mixins.add("minecraft.MixinGui");
            mixins.add("minecraft.MixinGuiIngame");
            mixins.add("minecraft.MixinGuiScreen");
            mixins.add("minecraft.MixinGuiNewChat");
            mixins.add("minecraft.MixinFontRenderer");
            mixins.add("minecraft.MixinChatLine");
            mixins.add("minecraft.MixinNetHandlerPlayClient");
            mixins.add("minecraft.MixinNetHandlerLoginClient");
            mixins.add("minecraft.AccessorS02PacketLoginSuccess");

            mixins.add("minecraftforge.MixinGuiInGameForge");
        } else {
            mixins.add("minecraft.MixinNetHandlerStatusServer");
            mixins.add("minecraft.MixinServerConfigurationManager");
        }

        return mixins;
    }

    @Override
    public String[] getASMTransformerClass() {
        return null;
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {}

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
