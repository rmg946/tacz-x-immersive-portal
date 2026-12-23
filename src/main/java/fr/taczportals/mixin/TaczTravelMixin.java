package fr.taczportals.mixin;

import com.tacz.guns.event.TravelToDimensionEvent;
import fr.taczportals.TaczPortals;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TravelToDimensionEvent.class, remap = false)
public class TaczTravelMixin {
    // Sans ça, TACZ annule le rechargement dès qu'on est près d'un portail.
    @Inject(method = "onTravelToDimension", at = @At("HEAD"), cancellable = true)
    private static void taczportals$ignoreQueries(EntityTravelToDimensionEvent event, CallbackInfo ci) {
        if (TaczPortals.PORTAL_QUERY.get()) ci.cancel();
    }
}
