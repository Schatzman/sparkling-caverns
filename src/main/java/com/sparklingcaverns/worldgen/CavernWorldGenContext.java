package com.sparklingcaverns.worldgen;

/**
 * Tracks re-entrant {@link net.minecraft.server.level.WorldGenRegion#setBlock} calls so
 * {@link net.minecraft.world.level.chunk.LevelChunk#setBlockState} can still apply cavern ore swaps when the chunk is
 * already {@link net.minecraft.world.level.chunk.ChunkStatus#FULL} (wrapped by {@link net.minecraft.world.level.chunk.ImposterProtoChunk}).
 */
public final class CavernWorldGenContext {

    private static final ThreadLocal<Integer> SET_BLOCK_DEPTH = ThreadLocal.withInitial(() -> 0);

    private CavernWorldGenContext() {
    }

    public static void enterWorldGenRegionSetBlock() {
        SET_BLOCK_DEPTH.set(SET_BLOCK_DEPTH.get() + 1);
    }

    public static void exitWorldGenRegionSetBlock() {
        int d = SET_BLOCK_DEPTH.get() - 1;
        if (d <= 0) {
            SET_BLOCK_DEPTH.remove();
        } else {
            SET_BLOCK_DEPTH.set(d);
        }
    }

    public static boolean inWorldGenRegionSetBlock() {
        return SET_BLOCK_DEPTH.get() > 0;
    }
}
