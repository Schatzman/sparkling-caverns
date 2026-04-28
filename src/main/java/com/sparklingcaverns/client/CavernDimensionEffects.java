package com.sparklingcaverns.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Darker, teal-biased overworld-style fog for the open cavern dimension. Authoritative instance is {@link #HOLDER};
 * referenced from {@link com.sparklingcaverns.mixin.CavernDimensionEffectsForTypeMixin}.
 */
public final class CavernDimensionEffects extends DimensionSpecialEffects.OverworldEffects {

    public static final DimensionSpecialEffects HOLDER = new CavernDimensionEffects();

    private CavernDimensionEffects() {
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 baseColor, float daylight) {
        Vec3 v = super.getBrightnessDependentFogColor(baseColor, daylight);
        // Stronger than before so the change is obvious vs default overworld blue wash
        return new Vec3(v.x * 0.26, v.y * 0.48, v.z * 0.70);
    }
}
