package com.sparklingcaverns.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Slightly darker, teal-biased overworld fog so the open cave dimension reads less "surface blue sky"
 * while keeping {@code has_ceiling:false} and overworld-style generation. Register on the client; reference
 * {@code sparkling_caverns:cavern} from the dimension type JSON {@code effects} field.
 */
public final class CavernDimensionEffects extends DimensionSpecialEffects.OverworldEffects {
    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 baseColor, float daylight) {
        Vec3 v = super.getBrightnessDependentFogColor(baseColor, daylight);
        return new Vec3(v.x * 0.42, v.y * 0.62, v.z * 0.82);
    }
}
