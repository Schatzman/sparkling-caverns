package com.sparklingcaverns.mixin;

import com.sparklingcaverns.worldgen.CavernBedrockCap;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Solid bedrock roof for the cavern dimension: after liquid carving and again after surface build.
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    @Inject(
            method = "applyCarvers",
            at = @At("TAIL")
    )
    private void sc$cavernBedrockCapAfterCarvers(
            WorldGenRegion region,
            long seed,
            RandomState randomState,
            BiomeManager biomeManager,
            StructureManager structureManager,
            ChunkAccess chunk,
            GenerationStep.Carving step,
            CallbackInfo ci
    ) {
        if (step != GenerationStep.Carving.LIQUID) {
            return;
        }
        CavernBedrockCap.fillTop(region, chunk);
    }

    @Inject(
            method = "buildSurface",
            at = @At("TAIL"),
            remap = true
    )
    private void sc$cavernBedrockCapAfterSurface(
            WorldGenRegion region,
            StructureManager structureManager,
            RandomState randomState,
            ChunkAccess chunk,
            CallbackInfo ci
    ) {
        CavernBedrockCap.fillTop(region, chunk);
    }
}
