package industries.angelic.tabfaces.access;

import net.minecraft.client.multiplayer.ServerData;

public interface IMixinServerPingHandler {

    void tabfaces$setServerData(ServerData serverData);
}
