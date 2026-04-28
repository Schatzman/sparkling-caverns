package com.sparklingcaverns.worldgen;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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

    /** Dev: {@code -Dsparklingcaverns.debugOreMutator=true} — rate-limited INFO when swapping bulk stone. */
    private static final boolean DEBUG_ORE = Boolean.getBoolean("sparklingcaverns.debugOreMutator");
    private static long lastDebugLogMs = 0L;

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

        if (state.is(BlockTags.BASE_STONE_OVERWORLD)) {
            debugBulkSwap(state, pos);
            boolean deep = state.is(Blocks.DEEPSLATE) || pos.getY() < 0;
            return deep
                    ? (r.nextBoolean() ? Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState() : Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState())
                    : (r.nextBoolean() ? Blocks.EMERALD_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState());
        }

        boolean deep = state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.DEEPSLATE_TILES)
                || state.is(Blocks.DEEPSLATE_BRICKS) || state.is(Blocks.POLISHED_DEEPSLATE) || pos.getY() < 0;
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
            debugBulkSwap(state, pos);
            return deep
                    ? (r.nextBoolean() ? Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState() : Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState())
                    : (r.nextBoolean() ? Blocks.EMERALD_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState());
        }
        return state;
    }

    private static synchronized void debugBulkSwap(BlockState state, BlockPos pos) {
        if (!DEBUG_ORE) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastDebugLogMs < 2500L) {
            return;
        }
        lastDebugLogMs = now;
        SparklingCavernsMod.LOG.info("[sparklingcaverns] ore mutator swap {} at {}", state.getBlock().getDescriptionId(), pos);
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

    /** Seed for chunk-gen RNG when {@link WorldGenRegion#getRandom()} is not in use. */
    public static long heightAccessorSeed(LevelHeightAccessor root) {
        if (root instanceof WorldGenRegion wgr) {
            return wgr.getSeed();
        }
        if (root instanceof ServerLevel sl) {
            return sl.getSeed();
        }
        return 0L;
    }

    @Nullable
    public static ResourceKey<Level> resolveDimensionKey(LevelHeightAccessor root, @Nullable Level levelFromChunk) {
        if (levelFromChunk instanceof ServerLevel sl) {
            return sl.dimension();
        }
        if (root instanceof WorldGenRegion wgr && wgr.getLevel() != null) {
            return wgr.getLevel().dimension();
        }
        if (root instanceof ServerLevel sl) {
            return sl.dimension();
        }
        return null;
    }
}
