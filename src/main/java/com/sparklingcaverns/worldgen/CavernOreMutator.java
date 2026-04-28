package com.sparklingcaverns.worldgen;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.jetbrains.annotations.Nullable;

/**
 * Shared bulk-rock replacement for the cavern dimension during world generation.
 */
public final class CavernOreMutator {

    private static final float VEIN_BREAK_CHANCE = 0.12F;
    private static final float RARE_GOLD_ROLL = 0.02F;
    private static final float DEEPSLATE_GOLD_EXTRA = 0.20F;
    private static final float DEEPSLATE_DEBRIS = 0.08F;
    private static final float OVERWORLD_GOLD_SUB = 0.12F;
    private static final float SHALLOW_GOLD_SWAP = 0.3F;

    private CavernOreMutator() {
    }

    public static BlockState mutateWorldGenRegion(WorldGenRegion wgr, BlockState state, BlockPos pos) {
        if (wgr.getLevel() == null) {
            return state;
        }
        if (!wgr.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            return state;
        }
        return mutateInner(state, pos, wgr.getRandom());
    }

    public static BlockState mutateChunkGen(BlockState state, BlockPos pos, RandomSource random) {
        return mutateInner(state, pos, random);
    }

    private static BlockState mutateInner(BlockState state, BlockPos pos, RandomSource r) {
        if (state.is(Blocks.DEEPSLATE_GOLD_ORE) && r.nextFloat() < SHALLOW_GOLD_SWAP) {
            return r.nextBoolean() ? Blocks.GOLD_ORE.defaultBlockState() : state;
        }
        if (isGeodeShell(state)) {
            return state;
        }

        if (state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE)) {
            boolean deep = pos.getY() < 0;
            return deep
                    ? (r.nextBoolean() ? Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState() : Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState())
                    : (r.nextBoolean() ? Blocks.EMERALD_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState());
        }

        boolean deep = pos.getY() < 0;
        if (isStoneTier(state)) {
            if (r.nextFloat() < VEIN_BREAK_CHANCE) {
                return state;
            }
            if (r.nextFloat() < RARE_GOLD_ROLL) {
                if (deep) {
                    if (r.nextFloat() < DEEPSLATE_GOLD_EXTRA) {
                        return Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState();
                    }
                    if (r.nextFloat() < DEEPSLATE_DEBRIS) {
                        return Blocks.ANCIENT_DEBRIS.defaultBlockState();
                    }
                } else if (r.nextFloat() < OVERWORLD_GOLD_SUB) {
                    return Blocks.GOLD_ORE.defaultBlockState();
                }
            }
            return deep
                    ? (r.nextBoolean() ? Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState() : Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState())
                    : (r.nextBoolean() ? Blocks.EMERALD_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState());
        }
        return state;
    }

    private static boolean isGeodeShell(BlockState state) {
        return state.is(Blocks.GRAVEL) || state.is(Blocks.CALCITE) || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.AMETHYST_BLOCK) || state.is(Blocks.BUDDING_AMETHYST)
                || state.is(Blocks.DIAMOND_BLOCK) || state.is(Blocks.EMERALD_BLOCK);
    }

    private static boolean isStoneTier(BlockState state) {
        return state.is(Blocks.COBBLESTONE) || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE) || state.is(Blocks.GRANITE) || state.is(Blocks.TUFF)
                || state.is(Blocks.DEEPSLATE_TILES) || state.is(Blocks.DEEPSLATE_BRICKS) || state.is(Blocks.POLISHED_DEEPSLATE);
    }

    /** @return seed for deterministic chunk-gen RNG when {@link WorldGenRegion#getRandom()} is unavailable */
    public static long heightAccessorSeed(ChunkAccess chunk) {
        var ha = chunk.getHeightAccessorForGeneration();
        if (ha instanceof WorldGenRegion wgr) {
            return wgr.getSeed();
        }
        if (ha instanceof ServerLevel sl) {
            return sl.getSeed();
        }
        return 0L;
    }

    @Nullable
    public static ResourceKey<Level> resolveDimensionKey(ChunkAccess chunk, Level levelFromChunk) {
        if (levelFromChunk instanceof ServerLevel sl) {
            return sl.dimension();
        }
        var ha = chunk.getHeightAccessorForGeneration();
        if (ha instanceof WorldGenRegion wgr && wgr.getLevel() != null) {
            return wgr.getLevel().dimension();
        }
        if (ha instanceof ServerLevel sl) {
            return sl.dimension();
        }
        return null;
    }
}
