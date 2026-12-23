package fr.taczportals.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;

// BulletMixin gère les balles : sans ça, les balles lentes seraient téléportées deux fois.
@Mixin(value = ServerTeleportationManager.class, remap = false)
public class TeleportManagerMixin {
    @Inject(method = "startTeleportingRegularEntity", at = @At("HEAD"), cancellable = true)
    private void taczportals$skipBullets(Portal portal, Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityKineticBullet) ci.cancel();
    }
}
