package com.sparklingcaverns.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Dark teal, low-brightness fog for the cavern dimension. {@link #HOLDER} is bound via
 * {@link com.sparklingcaverns.mixin.CavernDimensionEffectsForTypeMixin}.
 */
public final class CavernDimensionEffects extends DimensionSpecialEffects.OverworldEffects {

    public static final DimensionSpecialEffects HOLDER = new CavernDimensionEffects();

    private CavernDimensionEffects() {
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 baseColor, float daylight) {
        Vec3 v = super.getBrightnessDependentFogColor(baseColor, daylight);
        return new Vec3(v.x * 0.12, v.y * 0.22, v.z * 0.32);
    }
}
