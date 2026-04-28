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
 * Solid bedrock roof for the cavern dimension: after liquid carving and on every exit from
 * {@link NoiseBasedChunkGenerator#buildSurface(WorldGenRegion, StructureManager, RandomState, ChunkAccess)}
 * (including early return for void-terrain debug — TAIL would skip that path).
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    private static final String BUILD_SURFACE_WGR = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V";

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
            method = BUILD_SURFACE_WGR,
            at = @At(value = "RETURN", ordinal = 0),
            remap = true
    )
    private void sc$cavernBedrockCapSurfaceReturn0(
            WorldGenRegion region,
            StructureManager structureManager,
            RandomState randomState,
            ChunkAccess chunk,
            CallbackInfo ci
    ) {
        CavernBedrockCap.fillTop(region, chunk);
    }

    @Inject(
            method = BUILD_SURFACE_WGR,
            at = @At(value = "RETURN", ordinal = 1),
            remap = true
    )
    private void sc$cavernBedrockCapSurfaceReturn1(
            WorldGenRegion region,
            StructureManager structureManager,
            RandomState randomState,
            ChunkAccess chunk,
            CallbackInfo ci
    ) {
        CavernBedrockCap.fillTop(region, chunk);
    }
}
