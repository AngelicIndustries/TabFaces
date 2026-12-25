package industries.angelic.tabfaces.mixins.late.gtnhlib;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.widget.IParentWidget;
import com.cleanroommc.modularui.api.widget.IPositioned;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.gtnewhorizon.gtnhlib.integration.mui2.DisplayItem;
import com.gtnewhorizon.gtnhlib.integration.mui2.DisplayItemType;
import com.gtnewhorizon.gtnhlib.integration.mui2.TeamGui;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;
import industries.angelic.tabfaces.util.ClientUtil;

@SuppressWarnings("unused")
@Mixin(value = TeamGui.class, remap = false)
public abstract class MixinTeamGui {

    @Shadow
    @Final
    private static List<DisplayItem> displayList;

    // Each row holds the role, then the name. Closing the gap after the role leaves long names room before the buttons
    @WrapOperation(
        method = "createDisplayList",
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/modularui/widgets/TextWidget;marginRight(I)Lcom/cleanroommc/modularui/api/widget/IPositioned;",
            ordinal = 0))
    private IPositioned<?> tabfaces$closeGap(TextWidget<?> role, int margin, Operation<IPositioned<?>> original) {
        return original.call(role, Config.enableFacesInTeamGui ? 0 : margin);
    }

    @WrapOperation(
        method = "createDisplayList",
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/modularui/widgets/layout/Flow;child(Lcom/cleanroommc/modularui/api/widget/IWidget;)Lcom/cleanroommc/modularui/api/widget/IParentWidget;",
            ordinal = 1))
    private IParentWidget<?, ?> tabfaces$addFace(Flow row, IWidget name, Operation<IParentWidget<?, ?>> original,
        @Local(ordinal = 1) int index) {
        IDrawable face = (context, x, y, width, height, theme) -> {
            DisplayItem player = tabfaces$getPlayer(index);
            if (player != null) {
                ClientUtil.drawPlayerFace(
                    TabFaces.varInstanceClient.clientRegistry.getPlayerResourceLocation(player.uuid(), player.text()),
                    x,
                    y,
                    1.0F);
            }
        };
        // Rows without a role start with the face, which would touch the border
        original.call(
            row,
            IDrawable.EMPTY.asWidget()
                .size(3, 8)
                .setEnabledIf(w -> {
                    DisplayItem player = tabfaces$getPlayer(index);
                    return player != null && player.role() == null;
                }));
        original.call(
            row,
            face.asWidget()
                .size(8)
                .marginLeft(1)
                .marginRight(-1)
                .setEnabledIf(w -> tabfaces$getPlayer(index) != null));
        return original.call(row, name);
    }

    // Rows are reused as the list changes, and can be teams
    @Unique
    private static DisplayItem tabfaces$getPlayer(int index) {
        if (!Config.enableFacesInTeamGui || index >= displayList.size()) {
            return null;
        }
        DisplayItem item = displayList.get(index);
        return item.type() == DisplayItemType.PLAYER && item.uuid() != null ? item : null;
    }
}
