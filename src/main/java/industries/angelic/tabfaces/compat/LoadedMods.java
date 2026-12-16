package industries.angelic.tabfaces.compat;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import industries.angelic.tabfaces.TabFaces;

public class LoadedMods {

    public static final String SKINPORT_MODID = "skinport";
    public static final String SIMPLESKINBACKPORT_MODID = "simpleskinbackport";
    public static final String ANGELLIB_MODID = "angellib";
    public static final String WAWELAUTH_MODID = "wawelauth";
    public static final String CUSTOM_SKIN_LOADER_MODID = "customskinloader";

    public static boolean skinPortLoaded = false;
    public static boolean simpleSkinBackportLoaded = false;
    public static boolean angelLibLoaded = false;
    public static boolean wawelAuthLoaded = false;
    // Wawel Auth 1.0.7's skin queries, which pick where faces come from. Older versions are left to draw faces only.
    public static boolean wawelAuthSkinQueries = false;
    public static boolean customSkinLoaderLoaded = false;

    public static void init() {
        skinPortLoaded = Loader.isModLoaded(SKINPORT_MODID);
        simpleSkinBackportLoaded = Loader.isModLoaded(SIMPLESKINBACKPORT_MODID);
        angelLibLoaded = Loader.isModLoaded(ANGELLIB_MODID);
        wawelAuthLoaded = Loader.isModLoaded(WAWELAUTH_MODID);
        wawelAuthSkinQueries = wawelAuthLoaded && FMLCommonHandler.instance()
            .getSide()
            .isClient() && hasWawelAuthSkinQueries();
        customSkinLoaderLoaded = Loader.isModLoaded(CUSTOM_SKIN_LOADER_MODID);
    }

    private static boolean hasWawelAuthSkinQueries() {
        try {
            Class.forName("industries.angelic.wawelauth.api.skin.PlayerSkins", false, LoadedMods.class.getClassLoader())
                .getMethod("picksWorldSkins");
            return true;
        } catch (ReflectiveOperationException | LinkageError e) {
            TabFaces.LOG.warn("Wawel Auth is older than 1.0.7, faces are found as without it. Update Wawel Auth.");
            return false;
        }
    }
}
