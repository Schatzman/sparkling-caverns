package com.sparklingcaverns.worldgen;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Fills a thick bedrock slab at the top of the cavern dimension so the roof is obvious and survives later gen steps.
 */
public final class CavernBedrockCap {

    /** Inclusive layers from (maxBuildHeight - BEDROCK_LAYERS) through (maxBuildHeight - 1). */
    public static final int BEDROCK_LAYERS = 16;

    private CavernBedrockCap() {
    }

    public static void fillTop(WorldGenRegion region, ChunkAccess chunk) {
        if (region.getLevel() == null || !region.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            return;
        }
        int top = region.getMaxBuildHeight() - 1;
        int low = Math.max(region.getMinBuildHeight(), top - (BEDROCK_LAYERS - 1));
        int minX = chunk.getPos().getMinBlockX();
        int maxX = chunk.getPos().getMaxBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxZ = chunk.getPos().getMaxBlockZ();
        for (int y = low; y <= top; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    region.setBlock(new BlockPos(x, y, z), Blocks.BEDROCK.defaultBlockState(), 3, 0);
                }
            }
        }
    }
}
