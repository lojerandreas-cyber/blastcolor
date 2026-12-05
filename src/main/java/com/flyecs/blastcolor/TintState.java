package com.flyecs.blastcolor;

/**
 * Set by ArmorFeatureRendererMixin for the duration of one armor piece being rendered.
 * Read by EquipmentRendererMixin to decide whether to tint. Render thread only.
 */
public final class TintState {
    public static boolean active = false;

    private TintState() {}
}
