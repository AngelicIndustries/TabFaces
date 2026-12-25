package industries.angelic.tabfaces.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

@SuppressWarnings("unused")
@LateMixin
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class LateMixinLoader implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.tabfaces.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        final List<String> mixins = new ArrayList<>();
        if (Loader.isModLoaded("tabbychat") && FMLLaunchHandler.side()
            .isClient()) {
            mixins.add("tabbychat.MixinGuiNewChatTC");
            mixins.add("tabbychat.MixinTabbyChat");
            mixins.add("tabbychat.MixinTCSettingSlider");
        }
        if (Loader.isModLoaded("simpleskinbackport") && FMLLaunchHandler.side()
            .isClient()) {
            mixins.add("simpleskinbackport.MixinUtils");
        }
        if (Loader.isModLoaded("serverutilities")) {
            mixins.add("serverutilities.MixinServerUtilitiesCommonAccessor");
            mixins.add("serverutilities.MixinMessageLeaderboardResponse");
            mixins.add("serverutilities.MixinServerUtilitiesServerEventHandler");
            if (FMLLaunchHandler.side()
                .isClient()) {
                mixins.add("serverutilities.MixinGuiLeaderboard");
                mixins.add("serverutilities.MixinLeaderboardEntry");
                mixins.add("serverutilities.MixinPlayerEntry");
                mixins.add("serverutilities.MixinNotificationHandler");
            }
        }
        if (Loader.isModLoaded("OpenBlocks") && gravesStoreOwnerIds()) {
            mixins.add("openblocks.MixinTileEntityGrave");
            if (FMLLaunchHandler.side()
                .isClient()) {
                mixins.add("openblocks.MixinTileEntityGraveRenderer");
            }
        }
        if (Loader.isModLoaded("salutation") && FMLLaunchHandler.side()
            .isClient()) {
            mixins.add("salutation.MixinAdvancedTabCompleter");
        }
        if (Loader.isModLoaded("wawla") && FMLLaunchHandler.side()
            .isClient()) {
            mixins.add("wawla.MixinAddonGenericEntities");
            mixins.add("wawla.MixinAddonVanillaTiles");
        }
        if (Loader.isModLoaded("amazingtrophies") && FMLLaunchHandler.side()
            .isClient()) {
            mixins.add("amazingtrophies.MixinItemBlockTrophy");
            mixins.add("amazingtrophies.MixinRendererTrophy");
        }
        // The team screen needs ModularUI 2, and older GTNHLib versions don't have it
        if (Loader.isModLoaded("gtnhlib") && Loader.isModLoaded("modularui2")
            && FMLLaunchHandler.side()
                .isClient()
            && LateMixinLoader.class.getClassLoader()
                .getResource("com/gtnewhorizon/gtnhlib/integration/mui2/TeamGui.class") != null) {
            mixins.add("gtnhlib.MixinTeamGui");
        }
        return mixins;
    }

    /**
     * Only GTNH's OpenBlocks stores the ID of a grave's owner. Reads the class file, as loading it is too early here.
     */
    private static boolean gravesStoreOwnerIds() {
        try (InputStream in = LateMixinLoader.class.getClassLoader()
            .getResourceAsStream("openblocks/common/tileentity/TileEntityGrave.class")) {
            if (in == null) return false;
            ClassNode grave = new ClassNode();
            new ClassReader(in).accept(grave, ClassReader.SKIP_CODE);
            return grave.fields.stream()
                .anyMatch(field -> field.name.equals("ownerId") && field.desc.equals("Ljava/util/UUID;"));
        } catch (IOException e) {
            return false;
        }
    }
}
