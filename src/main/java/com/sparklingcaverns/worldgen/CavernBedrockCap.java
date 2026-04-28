package com.sparklingcaverns.worldgen;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Thin bedrock slab at the top of the cavern dimension (similar spirit to the nether roof: a few layers, not a thick slab).
 */
public final class CavernBedrockCap {

    /** Inclusive roof span is {@code layers} blocks: from {@code buildHeight - layers} through top. */
    public static final int BEDROCK_LAYERS_MIN = 1;
    public static final int BEDROCK_LAYERS_MAX = 4;

    private CavernBedrockCap() {
    }

    public static void fillTop(WorldGenRegion region, ChunkAccess chunk) {
        if (region.getLevel() == null || !region.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            return;
        }
        int top = region.getMaxBuildHeight() - 1;
        long salt = chunk.getPos().toLong() ^ region.getSeed();
        int layers = BEDROCK_LAYERS_MIN + RandomSource.create(salt).nextInt(BEDROCK_LAYERS_MAX - BEDROCK_LAYERS_MIN + 1);
        int low = Math.max(region.getMinBuildHeight(), top - (layers - 1));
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
