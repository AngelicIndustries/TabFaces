package industries.angelic.tabfaces.mixins.late.amazingtrophies;

import java.util.UUID;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;

import glowredman.amazingtrophies.trophy.ItemBlockTrophy;
import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.InlineFaces;
import industries.angelic.tabfaces.util.Util;

@SuppressWarnings("unused")
@Mixin(ItemBlockTrophy.class)
public abstract class MixinItemBlockTrophy {

    // After the two lines for an unknown player
    @WrapOperation(
        method = "addInformation",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/StatCollector;translateToLocalFormatted(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;",
            ordinal = 2))
    private String tabfaces$addFace(String key, Object[] args, Operation<String> original,
        @Local(argsOnly = true) ItemStack stack) {
        UUID id = Config.enableFacesInTrophies ? Util.parseUuid(
            stack.getTagCompound()
                .getString("uuid"))
            : null;
        if (id == null) {
            return original.call(key, args);
        }
        String name = (String) args[0];
        return original.call(key, new Object[] { InlineFaces.before(new GameProfile(id, name), name) });
    }
}
