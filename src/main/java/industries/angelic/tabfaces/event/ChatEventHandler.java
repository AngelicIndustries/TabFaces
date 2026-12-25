package industries.angelic.tabfaces.event;

import net.minecraftforge.client.event.ClientChatReceivedEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.tabfaces.util.MessageFaces;

public class ChatEventHandler {

    // Last, to mark what other mods made of the message
    @SuppressWarnings("unused")
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onChatReceived(ClientChatReceivedEvent event) {
        event.message = MessageFaces.markNames(event.message);
    }
}
