package industries.angelic.tabfaces.compat.serverutilities;

import net.minecraft.event.ClickEvent;
import net.minecraft.util.IChatComponent;

import industries.angelic.tabfaces.mixins.late.serverutilities.MixinServerUtilitiesCommonAccessor;

public class ModifyNameSubstitute {

    /*
     * The name in ServerUtilities' chat format gets vanilla's click event, which suggests /msg to the player. The
     * client finds the player behind a chat line by it, as for vanilla chat.
     */
    public static void substitute() {
        MixinServerUtilitiesCommonAccessor.getFormattingSubstitutes()
            .put("name", player -> {
                IChatComponent name = player.getDisplayName();
                name.getChatStyle()
                    .setChatClickEvent(
                        new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + player.getName() + " "));
                return name;
            });
    }
}
