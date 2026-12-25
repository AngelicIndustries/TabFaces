package industries.angelic.tabfaces.registries;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.properties.Property;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;
import industries.angelic.tabfaces.access.IMixinServerData;
import industries.angelic.tabfaces.compat.LoadedMods;
import industries.angelic.tabfaces.compat.skinport.SkinPortCompat;
import industries.angelic.tabfaces.compat.wawelauth.WawelAuthCompat;
import industries.angelic.tabfaces.util.ISkinCallbackMarker;
import industries.angelic.tabfaces.util.Util;
import industries.angelic.tabfaces.varinstances.VarInstanceClient;

public class ClientRegistry {

    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
        1,
        2,
        60L,
        TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(),
        new java.util.concurrent.ThreadFactory() {

            private final AtomicInteger counter = new AtomicInteger(0);

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "TabFaces-Worker-" + counter.getAndIncrement());
                t.setDaemon(true);
                return t;
            }
        });

    // Who a name stands for in the world. Server list entries aren't here: another server's player can share the name.
    private final Map<String, Data> byName = new ConcurrentHashMap<>();
    private final Map<UUID, Data> byUuid = new ConcurrentHashMap<>();
    // Whether the server joined last runs in offline mode, as its offline UUID for us says. There names don't
    // stand for Mojang profiles.
    private static volatile boolean offlineModeServer;
    // Our id on that server, which in offline mode isn't the account's
    private static volatile UUID ownId;
    private float tickCounter;

    public void onLoginProfile(GameProfile profile) {
        offlineModeServer = profile != null && profile.getId() != null
            && profile.getId()
                .version() == 3;
        ownId = profile == null ? null : profile.getId();
        TabFaces.debug("Joined a server in " + (offlineModeServer ? "offline" : "online") + " mode");
    }

    public Data getByDisplayName(String displayName) {
        return byName.get(nameKey(displayName));
    }

    /** A player's profile as the server we're on sent it. */
    public void insertWorldProfile(GameProfile profile) {
        if (profile == null || profile.getName() == null) {
            return;
        }

        Data data = getOrCreateInWorld(profile.getName(), profile.getId(), false, -1);
        synchronized (data) {
            data.displayName = profile.getName();
            if (data.profile == null || hasTextures(profile) && !sameTextures(data.profile, profile)) {
                data.profile = profile;
                data.unsignedAllowed = false;
                data.skinResourceLocation = null;
                data.realSkin = false;
                // A skin still loading is the old profile's
                data.skinLoading = false;
                ++data.requestId;
            }
        }
    }

    public ResourceLocation getTabMenuResourceLocation(String displayName, boolean removeAfterTTL, int ttl) {
        if (displayName == null || displayName.trim()
            .isEmpty()) {
            return getDefaultSkin();
        }

        UUID id = null;
        String name = plainName(displayName);
        for (AbstractClientPlayer player : getPlayersInWorld()) {
            GameProfile profile = player.getGameProfile();
            if (profile == null || profile.getId() == null || !name.equalsIgnoreCase(profile.getName())) {
                continue;
            }
            if (id != null && !id.equals(profile.getId())) {
                // Two players with this name, and nothing says which one is meant
                return getDefaultSkin();
            }
            id = profile.getId();
        }

        if (VarInstanceClient.minecraftRef.thePlayer != null
            && VarInstanceClient.minecraftRef.thePlayer.getDisplayName()
                .equals(displayName)) {
            return VarInstanceClient.minecraftRef.thePlayer.getLocationSkin();
        }

        return getWorldSkin(getOrCreateInWorld(displayName, id, removeAfterTTL, ttl));
    }

    /** The face of a player of the server we're on, who may be offline. */
    public ResourceLocation getPlayerResourceLocation(UUID id, String name) {
        EntityClientPlayerMP self = VarInstanceClient.minecraftRef.thePlayer;
        if (self != null && id.equals(ownId)) {
            return self.getLocationSkin();
        }
        return getWorldSkin(getOrCreateByUuid(name, id, false, -1));
    }

    /** The face for a profile from anywhere, which may lack the id or bring its own textures, as player heads do. */
    public ResourceLocation getProfileResourceLocation(GameProfile profile) {
        if (profile.getId() == null) {
            return getTabMenuResourceLocation(profile.getName(), false, -1);
        }
        if (!hasTextures(profile)) {
            return getPlayerResourceLocation(profile.getId(), profile.getName());
        }

        Data data = getOrCreateByUuid(profile.getName(), profile.getId(), false, -1);
        synchronized (data) {
            if (!hasTextures(data.profile)) {
                data.profile = profile;
                data.unsignedAllowed = true;
                data.skinResourceLocation = null;
                data.realSkin = false;
                data.skinLoading = false;
                ++data.requestId;
            }
        }
        ResourceLocation rl = getPlayerResourceLocation(profile.getId(), profile.getName());
        if (rl.equals(getDefaultSkin())) {
            // Wawel Auth doesn't know heads whose id is made up
            resolve(data);
            return data.hasRealSkin() ? data.skinResourceLocation : rl;
        }
        return rl;
    }

    /** The name of a player whose face was asked for, or null while it isn't known. */
    public String getPlayerName(UUID id) {
        for (AbstractClientPlayer player : getPlayersInWorld()) {
            if (id.equals(player.getUniqueID())) {
                return player.getCommandSenderName();
            }
        }

        Data data = byUuid.get(id);
        if (data == null) {
            return null;
        }
        if (hasTextures(data.profile)) {
            return data.profile.getName();
        }
        long now = System.currentTimeMillis();
        if (data.foundName == null && now >= data.findNameTimestamp
            && LoadedMods.wawelAuthSkinQueries
            && WawelAuthCompat.picksWorldSkins()) {
            data.findNameTimestamp = now + 1000;
            data.foundName = WawelAuthCompat.getWorldName(id);
        }
        return data.foundName;
    }

    private ResourceLocation getWorldSkin(Data data) {
        if (LoadedMods.wawelAuthSkinQueries && WawelAuthCompat.picksWorldSkins()) {
            ResourceLocation rl = WawelAuthCompat.getWorldSkin(data.id, data.displayName);
            return rl != null ? rl : getDefaultSkin();
        }
        resolve(data);
        return data.skinResourceLocation != null ? data.skinResourceLocation : getDefaultSkin();
    }

    /** The face for a line of a server entry's player list tooltip, or null to show the line without one. */
    public ResourceLocation getServerMenuResourceLocation(String displayName, ServerData serverData,
        boolean removeAfterTTL, int ttl) {
        if (isMetadataProfileName(displayName)) {
            return null;
        }

        // The profile from the entry's own ping, since the registry drops entries nobody looked at for a while
        GameProfile profile = findSampleProfile(serverData, displayName);
        if (profile == null || profile.getId() == null) {
            return null;
        }

        if (LoadedMods.wawelAuthSkinQueries && WawelAuthCompat.picksServerSkins(serverData)) {
            return WawelAuthCompat.getServerListSkin(serverData, profile.getId(), profile.getName());
        }

        Data data = getOrCreateByUuid(profile.getName(), profile.getId(), removeAfterTTL, ttl);
        resolve(data);
        return data.hasRealSkin() ? data.skinResourceLocation : null;
    }

    private static GameProfile findSampleProfile(ServerData serverData, String displayName) {
        GameProfile[] profiles = serverData instanceof IMixinServerData
            ? ((IMixinServerData) serverData).tabfaces$getSampleProfiles()
            : null;
        if (profiles == null) {
            return null;
        }
        for (GameProfile profile : profiles) {
            if (profile != null && profile.getName() != null
                && profile.getName()
                    .equals(displayName)) {
                return profile;
            }
        }
        return null;
    }

    // As vanilla finds skins: from the player in the world, else by profile from the game's session service, else
    // by name from its profile repository
    private void resolve(Data data) {
        data.lastAccessTimestamp = System.currentTimeMillis();
        clearStalePlaceholder(data);

        if (tryUseLivePlayer(data)) {
            return;
        }
        if (data.id == null) {
            maybeLookupName(data);
            return;
        }
        if (LoadedMods.skinPortLoaded && data.profile != null) {
            ResourceLocation skinPortSkin = SkinPortCompat.getSkin(data.profile);
            if (skinPortSkin != null) {
                markResolved(data, skinPortSkin, true);
            } else if (data.skinResourceLocation == null) {
                data.skinResourceLocation = getDefaultSkin();
            }
            return;
        }
        if (data.skinLoading) {
            if (shouldRetry(data)) {
                markPlaceholder(data);
            }
            return;
        }
        if (!hasTextures(data.profile)) {
            maybeResolveProfile(data);
            if (LoadedMods.customSkinLoaderLoaded && data.profile != null && data.skinResourceLocation == null) {
                maybeRequestVanillaSkin(data);
            }
            return;
        }
        if (data.skinResourceLocation == null) {
            maybeRequestVanillaSkin(data);
        }
    }

    private boolean tryUseLivePlayer(Data data) {
        if (data.id == null) {
            return false;
        }
        for (AbstractClientPlayer player : getPlayersInWorld()) {
            GameProfile profile = player.getGameProfile();
            if (profile == null || !data.id.equals(profile.getId())) {
                continue;
            }

            insertWorldProfile(profile);
            if (player.func_152123_o()) {
                markResolved(data, player.getLocationSkin(), true);
            }
            return true;
        }
        return false;
    }

    private static List<AbstractClientPlayer> getPlayersInWorld() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) {
            return Collections.emptyList();
        }
        List<AbstractClientPlayer> players = new ArrayList<>();
        for (Object player : mc.theWorld.playerEntities) {
            if (player instanceof AbstractClientPlayer) {
                players.add((AbstractClientPlayer) player);
            }
        }
        return players;
    }

    private void maybeResolveProfile(Data data) {
        synchronized (data) {
            if (data.profileLoading || !shouldRetry(data)) {
                return;
            }
            data.profileLoading = true;
            data.lastAttemptTimestamp = System.currentTimeMillis();
        }

        EXECUTOR.submit(() -> {
            GameProfile profile = Util.getFullProfile(data.id, data.displayName);
            synchronized (data) {
                data.profileLoading = false;
                data.profile = preferFullProfile(data.profile, profile);
                if (hasTextures(profile)) {
                    data.skinLoading = false;
                    data.skinResourceLocation = null;
                }
            }

            if (hasTextures(profile) || LoadedMods.customSkinLoaderLoaded) {
                maybeRequestVanillaSkin(data);
            } else {
                markPlaceholder(data);
            }
        });
    }

    private void maybeRequestVanillaSkin(Data data) {
        final GameProfile profile;
        final int requestId;
        synchronized (data) {
            if (data.skinLoading || data.profile == null) {
                return;
            }
            if (!hasTextures(data.profile) && !LoadedMods.customSkinLoaderLoaded) {
                return;
            }
            data.skinLoading = true;
            data.lastAttemptTimestamp = System.currentTimeMillis();
            requestId = ++data.requestId;
            profile = data.profile;
        }

        Minecraft.getMinecraft()
            .func_152342_ad()
            .func_152790_a(profile, new RegistrySkinCallback(data, requestId), !data.unsignedAllowed);
    }

    private void maybeLookupName(Data data) {
        String name = StringUtils.stripControlCodes(data.displayName)
            .trim();
        long now = System.currentTimeMillis();
        synchronized (data) {
            if (data.nameLoading || now < data.nameRetryTimestamp) {
                return;
            }
            if (offlineModeServer || !Util.isPlayerName(name)) {
                data.nameRetryTimestamp = Long.MAX_VALUE;
                markPlaceholder(data);
                return;
            }
            data.nameLoading = true;
        }

        EXECUTOR.submit(() -> {
            GameProfile found = null;
            long retryAfterSeconds = Config.failedRetrySeconds;
            try {
                found = Util.findProfileByName(name);
                // A name without a profile stays without one for a while
                retryAfterSeconds = Config.skinTtl;
            } catch (Exception e) {
                TabFaces.debug("Profile lookup failed for " + name + ": " + e.getMessage());
            }

            synchronized (data) {
                data.nameLoading = false;
                if (found != null && found.getId() != null) {
                    linkUuid(data, found.getId());
                    // Fetch the skin at once rather than after the retry delay
                    data.lastAttemptTimestamp = 0;
                } else {
                    data.nameRetryTimestamp = System.currentTimeMillis() + retryAfterSeconds * 1000L;
                    markPlaceholder(data);
                }
            }
        });
    }

    /** The entry for a player in the world. With an id, the name stands for that player from now on. */
    private Data getOrCreateInWorld(String displayName, UUID id, boolean removeAfterTTL, int ttl) {
        String key = nameKey(displayName);
        Data data = byName.get(key);
        if (data == null || id != null && !id.equals(data.id)) {
            if (id != null) {
                data = getOrCreateByUuid(displayName, id, removeAfterTTL, ttl);
                byName.put(key, data);
            } else {
                Data created = new Data(displayName, removeAfterTTL, ttl);
                Data raced = byName.putIfAbsent(key, created);
                data = raced == null ? created : raced;
            }
        }
        data.touch(removeAfterTTL, ttl);
        return data;
    }

    private Data getOrCreateByUuid(String displayName, UUID id, boolean removeAfterTTL, int ttl) {
        Data data = byUuid.get(id);
        if (data == null) {
            Data created = new Data(displayName, removeAfterTTL, ttl);
            created.id = id;
            created.profile = new GameProfile(id, displayName);
            Data raced = byUuid.putIfAbsent(id, created);
            data = raced == null ? created : raced;
        }
        data.touch(removeAfterTTL, ttl);
        return data;
    }

    /** Gives an entry known only by name the id its name was found to have. */
    private void linkUuid(Data data, UUID id) {
        data.id = id;
        data.profile = new GameProfile(id, data.displayName);
        Data known = byUuid.putIfAbsent(id, data);
        if (known != null) {
            known.touch(data.removeAfterTTL, data.ttl);
            byName.replace(nameKey(data.displayName), data, known);
        }
    }

    private void markResolved(Data data, ResourceLocation resourceLocation, boolean realSkin) {
        synchronized (data) {
            data.skinResourceLocation = resourceLocation;
            data.realSkin = realSkin;
            data.skinLoading = false;
            data.lastAttemptTimestamp = System.currentTimeMillis();
            data.lastResolvedTimestamp = data.lastAttemptTimestamp;
        }
    }

    private void markPlaceholder(Data data) {
        markResolved(data, getDefaultSkin(), false);
    }

    private void clearStalePlaceholder(Data data) {
        if (!data.realSkin && data.skinResourceLocation != null && shouldRetry(data)) {
            synchronized (data) {
                data.skinResourceLocation = null;
                data.skinLoading = false;
            }
        }
    }

    private boolean shouldRetry(Data data) {
        return System.currentTimeMillis() - data.lastAttemptTimestamp >= Config.failedRetrySeconds * 1000L;
    }

    private static GameProfile preferFullProfile(GameProfile current, GameProfile incoming) {
        if (incoming == null) {
            return current;
        }
        return !hasTextures(current) && hasTextures(incoming) ? incoming : current;
    }

    private static boolean hasTextures(GameProfile profile) {
        return profile != null && profile.getProperties() != null
            && profile.getProperties()
                .containsKey("textures");
    }

    private static boolean sameTextures(GameProfile a, GameProfile b) {
        return texturesValue(a).equals(texturesValue(b));
    }

    private static String texturesValue(GameProfile profile) {
        if (hasTextures(profile)) {
            for (Property property : profile.getProperties()
                .get("textures")) {
                return property.getValue();
            }
        }
        return "";
    }

    private static boolean isMetadataProfileName(String name) {
        return name != null && name.indexOf('\u00A7') >= 0;
    }

    private ResourceLocation getDefaultSkin() {
        return Config.showQuestionMarkIfUnknown ? TabFaces.varInstanceClient.defaultResourceLocation
            : AbstractClientPlayer.locationStevePng;
    }

    private static String nameKey(String displayName) {
        return displayName == null ? "" : plainName(displayName).toLowerCase(Locale.ROOT);
    }

    private static String plainName(String displayName) {
        return StringUtils.stripControlCodes(displayName)
            .trim();
    }

    public void clear() {
        byName.clear();
        byUuid.clear();
        offlineModeServer = false;
    }

    public void tick() {
        if (++tickCounter / 20.0 < Config.skinTtlInterval) {
            return;
        }
        tickCounter = 0;

        long now = System.currentTimeMillis();
        expire(byName.values(), now);
        expire(byUuid.values(), now);
    }

    private static void expire(Collection<Data> entries, long now) {
        Iterator<Data> iterator = entries.iterator();
        while (iterator.hasNext()) {
            Data data = iterator.next();
            long timestamp = data.removeAfterTTL ? data.lastAccessTimestamp : data.lastResolvedTimestamp;
            if ((now - timestamp) / 1000 <= data.ttl) {
                continue;
            }

            if (data.removeAfterTTL) {
                iterator.remove();
            } else {
                synchronized (data) {
                    data.skinResourceLocation = null;
                    data.realSkin = false;
                    data.skinLoading = false;
                }
            }
        }
    }

    private static class RegistrySkinCallback implements SkinManager.SkinAvailableCallback, ISkinCallbackMarker {

        private final Data data;
        private final int requestId;

        private RegistrySkinCallback(Data data, int requestId) {
            this.data = data;
            this.requestId = requestId;
        }

        @Override
        public void func_152121_a(MinecraftProfileTexture.Type skinPart, ResourceLocation skinLoc) {
            if (skinPart != MinecraftProfileTexture.Type.SKIN || skinLoc == null) {
                return;
            }
            synchronized (data) {
                if (requestId == data.requestId) {
                    data.skinResourceLocation = skinLoc;
                    data.realSkin = true;
                    data.skinLoading = false;
                    data.lastResolvedTimestamp = System.currentTimeMillis();
                }
            }
        }
    }

    public static class Data {

        public volatile String displayName;
        public volatile UUID id;
        public volatile ResourceLocation skinResourceLocation;
        volatile GameProfile profile;
        volatile boolean realSkin;
        // For player heads, as vanilla draws them
        volatile boolean unsignedAllowed;
        String foundName;
        long findNameTimestamp;
        volatile boolean profileLoading;
        volatile boolean skinLoading;
        volatile boolean nameLoading;
        volatile long nameRetryTimestamp;
        volatile int requestId;
        volatile long lastAttemptTimestamp;
        volatile long lastAccessTimestamp;
        volatile long lastResolvedTimestamp;
        boolean removeAfterTTL;
        int ttl;

        Data(String displayName, boolean removeAfterTTL, int ttl) {
            long now = System.currentTimeMillis();
            this.displayName = displayName;
            this.lastAccessTimestamp = now;
            this.lastResolvedTimestamp = now;
            this.removeAfterTTL = removeAfterTTL;
            this.ttl = ttl == -1 ? Config.skinTtl : ttl;
        }

        void touch(boolean removeAfterTTL, int ttl) {
            this.lastAccessTimestamp = System.currentTimeMillis();
            if (!removeAfterTTL) {
                this.removeAfterTTL = false;
                this.ttl = ttl == -1 ? Config.skinTtl : ttl;
            } else if (this.removeAfterTTL && ttl != -1) {
                this.ttl = ttl;
            }
        }

        public boolean hasRealSkin() {
            return realSkin && skinResourceLocation != null;
        }
    }
}
