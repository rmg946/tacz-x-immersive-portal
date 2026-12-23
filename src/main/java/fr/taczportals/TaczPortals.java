package fr.taczportals;

import net.minecraftforge.fml.common.Mod;

@Mod("taczportals")
public class TaczPortals {
    // Vrai pendant qu'Immersive Portals demande seulement si une entité peut traverser.
    public static final ThreadLocal<Boolean> PORTAL_QUERY = ThreadLocal.withInitial(() -> false);
}
