package fr.taczportals.mixin;

import fr.taczportals.TaczPortals;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import qouteall.imm_ptl.core.portal.Portal;

@Mixin(value = Portal.class, remap = false)
public class PortalMixin {
    // La version Forge déclenche l'événement de voyage à chaque simple vérification : on le marque.
    @Redirect(method = "canTeleportEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/common/ForgeHooks;onTravelToDimension(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Z"))
    private boolean taczportals$markQuery(Entity entity, ResourceKey<Level> dimension) {
        TaczPortals.PORTAL_QUERY.set(true);
        try {
            return ForgeHooks.onTravelToDimension(entity, dimension);
        } finally {
            TaczPortals.PORTAL_QUERY.set(false);
        }
    }
}
