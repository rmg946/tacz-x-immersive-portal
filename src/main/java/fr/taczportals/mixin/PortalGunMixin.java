package fr.taczportals.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.portal.PortalUtils;

// @Pseudo : Portal Gun reste facultatif.
@Pseudo
// Premier nom : Portal Gun Forge. Second : Portal Gun Fabric.
@Mixin(targets = {"tk.meowmc.portalgun.items.PortalGunItem", "portalgun.items.PortalGunItem"}, remap = false)
public class PortalGunMixin {
    // Le Portal Gun vise exprès à travers les portails : on refuse le tir si un portail est avant le mur.
    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void taczportals$noShotThroughPortal(ServerPlayer player, InteractionHand hand, @Coerce Object side,
                                                 CallbackInfoReturnable<Boolean> cir) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1).scale(100));
        var portalHit = PortalUtils.raytracePortals(player.level(), start, end, true, Portal::isVisible);
        if (portalHit.isEmpty()) return;

        BlockHitResult block = player.level().clip(new ClipContext(
                start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (block.getType() == HitResult.Type.MISS
                || start.distanceToSqr(portalHit.get().getSecond()) < start.distanceToSqr(block.getLocation())) {
            // Même cooldown que le Portal Gun (4 ticks) : le tir refusé se voit dans la barre d’action.
            player.getCooldowns().addCooldown(player.getItemInHand(hand).getItem(), 4);
            cir.setReturnValue(false);
        }
    }
}
