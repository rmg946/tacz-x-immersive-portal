package fr.taczportals.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.EntityUtil;
import com.tacz.guns.util.block.BlockRayTrace;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.IPGlobal;
import qouteall.imm_ptl.core.McHelper;
import qouteall.imm_ptl.core.portal.Portal;

@Mixin(EntityKineticBullet.class)
public abstract class BulletMixin {
    @Shadow(remap = false)
    private Vec3 startPos;

    // Avant que TACZ teste les blocs : sinon la balle s'arrête dans le mur derrière le portail.
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void taczportals$crossPortals(CallbackInfo ci) {
        EntityKineticBullet bullet = (EntityKineticBullet) (Object) this;
        Level level = bullet.level();

        // 8 au maximum : deux portails face à face ne doivent pas boucler sans fin.
        for (int i = 0; i < 8 && !bullet.isRemoved(); i++) {
            Vec3 start = bullet.position();
            Vec3 motion = bullet.getDeltaMovement();
            Vec3 end = start.add(motion);

            Portal portal = null;
            Vec3 hit = null;
            // shortcut: portails de plus de 16 blocs peut-être ignorés, augmenter la marge si besoin.
            for (Portal p : McHelper.getEntitiesNearby(level, start, Portal.class, motion.length() + 8)) {
                Vec3 h = p.canTeleportEntity(bullet) ? p.rayTrace(start, end) : null;
                if (h != null && (hit == null || start.distanceToSqr(h) < start.distanceToSqr(hit))) {
                    portal = p;
                    hit = h;
                }
            }
            if (portal == null) return;

            // Un bloc ou une entité avant le portail : TACZ le traite normalement.
            Vec3 beforePortal = hit.subtract(motion.normalize().scale(1.0E-4));
            if (BlockRayTrace.rayTraceBlocks(level, new ClipContext(start, beforePortal,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, bullet)).getType() != HitResult.Type.MISS) return;
            // shortcut: une balle perforante qui touche une entité juste devant le portail ne le traverse pas.
            if (!level.isClientSide && EntityUtil.findEntityOnPath(bullet, start, hit) != null) return;

            boolean otherDimension = portal.getDestDim() != level.dimension();
            // Côté client, le serveur renverra la balle dans la nouvelle dimension.
            if (level.isClientSide && otherDimension) {
                bullet.discard();
                ci.cancel();
                return;
            }

            Vec3 newMotion = portal.transformLocalVec(motion);
            Vec3 newPos = portal.transformPoint(hit).add(newMotion.normalize().scale(0.05));
            // La distance parcourue sert au calcul des dégâts : on déplace aussi le point de départ.
            if (startPos != null) startPos = portal.transformPoint(startPos);
            bullet.setDeltaMovement(newMotion);

            if (otherDimension) {
                Vec3 newEyePos = newPos.add(0, bullet.getEyeHeight(), 0);
                Portal target = portal;
                // Changement de monde reporté hors du tick de l'entité. false = même objet, données conservées.
                IPGlobal.serverTaskList.addTask(() -> {
                    if (!bullet.isRemoved()) {
                        IPGlobal.serverTeleportationManager.changeEntityDimension(bullet, target.getDestDim(), newEyePos, false);
                        bullet.setOldPosAndRot();
                    }
                    return true;
                });
                ci.cancel();
                return;
            }

            bullet.setPos(newPos.x, newPos.y, newPos.z);
            bullet.setOldPosAndRot();
        }
    }
}
