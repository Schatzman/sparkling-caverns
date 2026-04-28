package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.client.CavernDimensionEffects;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures {@link DimensionSpecialEffects#forType} resolves our custom effects id regardless of registry init order.
 * Fabric's {@code registerDimensionEffects} can run after first lookups in some builds; this HEAD inject is authoritative.
 */
@Mixin(DimensionSpecialEffects.class)
public final class CavernDimensionEffectsForTypeMixin {

    private static final ResourceLocation SC_CAVERN_EFFECTS = new ResourceLocation(SparklingCavernsMod.MOD_ID, "cavern");

    @Inject(method = "forType", at = @At("HEAD"), cancellable = true)
    private static void sc$cavernEffects(DimensionType dimensionType, CallbackInfoReturnable<DimensionSpecialEffects> cir) {
        if (dimensionType.effectsLocation().equals(SC_CAVERN_EFFECTS)) {
            cir.setReturnValue(CavernDimensionEffects.HOLDER);
        }
    }
}
