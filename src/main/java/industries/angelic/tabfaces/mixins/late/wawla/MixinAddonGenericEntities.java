package industries.angelic.tabfaces.mixins.late.wawla;

import java.util.UUID;

import net.darkhax.wawla.addons.generic.AddonGenericEntities;
import net.minecraft.util.StatCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.Config;
import industries.angelic.tabfaces.TabFaces;
import industries.angelic.tabfaces.util.InlineFaces;
import industries.angelic.tabfaces.util.Util;

@SuppressWarnings("unused")
@Mixin(value = AddonGenericEntities.class, remap = false)
public abstract class MixinAddonGenericEntities {

    @WrapOperation(
        method = "getWailaBody",
        at = @At(
            value = "INVOKE",
            target = "Lnet/darkhax/wawla/util/Utilities;getUsernameByUUID(Ljava/lang/String;)Ljava/lang/String;"))
    private String tabfaces$addOwnerFace(String ownerId, Operation<String> original) {
        String name = original.call(ownerId);
        UUID id = Config.enableFacesInWawla ? Util.parseUuid(ownerId) : null;
        if (id == null) {
            return name;
        }
        // On a server Wawla knows nobody's name
        if (name.equals(StatCollector.translateToLocal("tooltip.wawla.unknownplayer"))) {
            String found = TabFaces.varInstanceClient.clientRegistry.getPlayerName(id);
            if (found != null) {
                name = found;
            }
        }
        return InlineFaces.before(new GameProfile(id, name), name);
    }
}
