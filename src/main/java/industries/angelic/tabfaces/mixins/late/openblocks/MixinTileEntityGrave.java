package industries.angelic.tabfaces.mixins.late.openblocks;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.tabfaces.compat.openblocks.GraveOwner;
import openblocks.common.tileentity.TileEntityGrave;
import openmods.tileentity.SyncedTileEntity;

@SuppressWarnings("unused")
@Mixin(value = TileEntityGrave.class, remap = false)
public abstract class MixinTileEntityGrave extends SyncedTileEntity implements GraveOwner.Holder {

    @Shadow
    private UUID ownerId;

    // After OpenBlocks' own values, so those keep their numbers for clients without TabFaces
    @Inject(method = "<init>", at = @At("TAIL"))
    private void tabfaces$syncOwner(CallbackInfo ci) {
        addSyncedObject("tabfacesOwner", new GraveOwner(this));
    }

    @Override
    public UUID tabfaces$getOwner() {
        return ownerId;
    }

    @Override
    public void tabfaces$setOwner(UUID owner) {
        ownerId = owner;
    }
}
