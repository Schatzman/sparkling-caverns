package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Solid bedrock roof for the cavern dimension after carvers finish (avoids void / open sky at max Y).
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    /** Layers of bedrock at the top of the world (inclusive), working downward from max build height - 1. */
    @Inject(
            method = "applyCarvers",
            at = @At("TAIL")
    )
    private void sc$cavernBedrockCap(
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
        if (region.getLevel() == null || !region.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            return;
        }
        int top = region.getMaxBuildHeight() - 1;
        int floorY = top - 3;
        int minX = chunk.getPos().getMinBlockX();
        int maxX = chunk.getPos().getMaxBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxZ = chunk.getPos().getMaxBlockZ();
        for (int y = floorY; y <= top; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    region.setBlock(new BlockPos(x, y, z), Blocks.BEDROCK.defaultBlockState(), 3, 0);
                }
            }
        }
    }
}
