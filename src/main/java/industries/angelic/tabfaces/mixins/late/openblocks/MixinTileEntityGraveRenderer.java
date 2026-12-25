package industries.angelic.tabfaces.mixins.late.openblocks;

import java.util.UUID;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.compat.openblocks.GraveOwner;
import industries.angelic.tabfaces.util.InlineFaces;
import openblocks.client.renderer.tileentity.TileEntityGraveRenderer;

@SuppressWarnings("unused")
@Mixin(TileEntityGraveRenderer.class)
public abstract class MixinTileEntityGraveRenderer {

    // Graves with an inscription of their own have no owner
    @ModifyExpressionValue(
        method = "renderTileEntityAt",
        at = @At(
            value = "INVOKE",
            target = "Lopenblocks/common/tileentity/TileEntityGrave;getUsername()Ljava/lang/String;",
            remap = false))
    private String tabfaces$addFace(String name, @Local(argsOnly = true) TileEntity grave) {
        UUID owner = ((GraveOwner.Holder) grave).tabfaces$getOwner();
        return !Config.enableFacesOnGravestones || owner == null || name == null || name.isEmpty() ? name
            : InlineFaces.before(new GameProfile(owner, name), name);
    }
}
