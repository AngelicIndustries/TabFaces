package industries.angelic.tabfaces.mixins.late.wawla;

import net.darkhax.wawla.addons.vanillamc.AddonVanillaTiles;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.util.InlineFaces;

@SuppressWarnings("unused")
@Mixin(value = AddonVanillaTiles.class, remap = false)
public abstract class MixinAddonVanillaTiles {

    // The owner of a player head
    @WrapOperation(
        method = "getWailaBody",
        at = @At(value = "INVOKE", target = "Lcom/mojang/authlib/GameProfile;getName()Ljava/lang/String;"))
    private String tabfaces$addOwnerFace(GameProfile owner, Operation<String> original) {
        String name = original.call(owner);
        return Config.enableFacesInWawla && name != null ? InlineFaces.before(owner, name) : name;
    }
}
