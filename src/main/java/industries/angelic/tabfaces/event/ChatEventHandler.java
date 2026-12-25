package industries.angelic.tabfaces.event;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.tabfaces.util.MessageFaces;

public class ChatEventHandler {

    // Last, to mark what other mods made of the message
    @SuppressWarnings("unused")
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onChatReceived(ClientChatReceivedEvent event) {
        GuiNewChat chat = Minecraft.getMinecraft().ingameGUI.getChatGUI();
        List<IChatComponent> lines = MessageFaces.markReceived(event.message, chat);
        for (IChatComponent line : lines.subList(0, lines.size() - 1)) {
            chat.printChatMessage(line);
        }
        event.message = lines.get(lines.size() - 1);
    }
}
