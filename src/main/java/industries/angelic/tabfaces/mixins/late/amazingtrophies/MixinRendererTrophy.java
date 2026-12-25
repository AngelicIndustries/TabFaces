package industries.angelic.tabfaces.mixins.late.amazingtrophies;

import java.util.UUID;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;

import glowredman.amazingtrophies.trophy.RendererTrophy;
import glowredman.amazingtrophies.trophy.TileEntityTrophy;
import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.InlineFaces;
import industries.angelic.tabfaces.util.Util;

@SuppressWarnings("unused")
@Mixin(RendererTrophy.class)
public abstract class MixinRendererTrophy {

    @ModifyArg(
        method = "renderTileEntityAt",
        at = @At(
            value = "INVOKE",
            target = "Lglowredman/amazingtrophies/api/TrophyModelHandler;render(DDDILjava/lang/String;JF)V",
            remap = false))
    private String tabfaces$addFaceToPlaced(String name, @Local(argsOnly = true) TileEntity trophy) {
        return tabfaces$addFace(name, ((TileEntityTrophy) trophy).getPlayerUUID());
    }

    @ModifyArg(
        method = "renderItem",
        at = @At(
            value = "INVOKE",
            target = "Lglowredman/amazingtrophies/api/TrophyModelHandler;render(DDDILjava/lang/String;JF)V"),
        remap = false)
    private String tabfaces$addFaceToItem(String name, @Local(argsOnly = true) ItemStack trophy) {
        return tabfaces$addFace(
            name,
            trophy.hasTagCompound() ? Util.parseUuid(
                trophy.getTagCompound()
                    .getString("uuid"))
                : null);
    }

    // No name means no label
    @Unique
    private static String tabfaces$addFace(String name, UUID id) {
        return !Config.enableFacesInTrophies || name == null || name.isEmpty() || id == null ? name
            : InlineFaces.before(new GameProfile(id, name), name);
    }
}
