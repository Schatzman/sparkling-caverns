package com.sparklingcaverns.worldgen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks re-entrant {@link net.minecraft.server.level.WorldGenRegion#setBlock} calls so
 * {@link net.minecraft.world.level.chunk.LevelChunk#setBlockState} can still apply cavern ore swaps when the chunk is
 * already {@link net.minecraft.world.level.chunk.ChunkStatus#FULL} (wrapped by {@link net.minecraft.world.level.chunk.ImposterProtoChunk}).
 * <p>
 * Also records the active dimension during {@link WorldGenRegion#setBlock} so {@link net.minecraft.world.level.chunk.ProtoChunk}
 * paths whose {@code levelHeightAccessor} does not resolve to a level can still detect the cavern dimension.
 */
public final class CavernWorldGenContext {

    private static final ThreadLocal<Integer> SET_BLOCK_DEPTH = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<ResourceKey<Level>> ACTIVE_GEN_DIMENSION = new ThreadLocal<>();

    private CavernWorldGenContext() {
    }

    public static void enterWorldGenRegionSetBlock(WorldGenRegion region) {
        SET_BLOCK_DEPTH.set(SET_BLOCK_DEPTH.get() + 1);
        if (region.getLevel() != null) {
            ACTIVE_GEN_DIMENSION.set(region.getLevel().dimension());
        }
    }

    public static void exitWorldGenRegionSetBlock() {
        int d = SET_BLOCK_DEPTH.get() - 1;
        if (d <= 0) {
            SET_BLOCK_DEPTH.remove();
            ACTIVE_GEN_DIMENSION.remove();
        } else {
            SET_BLOCK_DEPTH.set(d);
        }
    }

    public static boolean inWorldGenRegionSetBlock() {
        return SET_BLOCK_DEPTH.get() > 0;
    }

    @Nullable
    public static ResourceKey<Level> activeGenDimension() {
        return ACTIVE_GEN_DIMENSION.get();
    }
}
