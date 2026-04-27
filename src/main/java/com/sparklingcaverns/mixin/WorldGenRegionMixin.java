package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Cavern dimension palette: replace vanilla "bulk rock" with emerald/diamond ores during worldgen.
 * <p>
 * Design ratios (tunable):
 * <ul>
 *     <li>Stone-tier (Y &gt;= 0): ~88% emerald or diamond ore (even split), ~12% unchanged for vein texture.</li>
 *     <li>Deepslate-tier (Y &lt; 0): ~88% deepslate emerald or diamond ore (even), ~12% unchanged.</li>
 *     <li>Tuff and polished deepslate variants: same rules as surrounding tier by Y.</li>
 *     <li>Rare (~2% of replacements): gold ore paths; deepslate branch can yield ancient debris.</li>
 * </ul>
 * Gravel, calcite, smooth_basalt, amethyst (geode shells) are not remapped.
 * <p>
 * DEEPSLATE_GOLD_ORE: small chance to swap to GOLD_ORE (shallow "leak") for variety.
 */
@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {

    private static final float VEIN_BREAK_CHANCE = 0.12F;
    private static final float RARE_GOLD_ROLL = 0.02F;
    private static final float DEEPSLATE_GOLD_EXTRA = 0.20F;
    private static final float DEEPSLATE_DEBRIS = 0.08F;
    private static final float OVERWORLD_GOLD_SUB = 0.12F;
    private static final float SHALLOW_GOLD_SWAP = 0.3F;

    @ModifyVariable(
            method = "setBlock",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 1
    )
    private BlockState sc$mutOres(BlockState state, BlockPos pos) {
        WorldGenRegion wgr = (WorldGenRegion) (Object) this;
        if (wgr.getLevel() == null) {
            return state;
        }
        if (!wgr.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            return state;
        }
        if (state.is(Blocks.DEEPSLATE_GOLD_ORE) && wgr.getRandom().nextFloat() < SHALLOW_GOLD_SWAP) {
            return wgr.getRandom().nextBoolean() ? Blocks.GOLD_ORE.defaultBlockState() : state;
        }
        if (isGeodeShell(state)) {
            return state;
        }

        boolean deep = pos.getY() < 0;
        RandomSource r = wgr.getRandom();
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
                || state.is(Blocks.AMETHYST_BLOCK) || state.is(Blocks.BUDDING_AMETHYST);
    }

    private static boolean isStoneTier(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE) || state.is(Blocks.TUFF) || state.is(Blocks.DEEPSLATE_TILES)
                || state.is(Blocks.DEEPSLATE_BRICKS) || state.is(Blocks.POLISHED_DEEPSLATE);
    }
}
