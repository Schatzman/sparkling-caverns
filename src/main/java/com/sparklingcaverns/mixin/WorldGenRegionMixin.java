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

@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {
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
        boolean stoneLike = state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE) || state.is(Blocks.GRANITE);
        if (!stoneLike) {
            if (state.is(Blocks.DEEPSLATE_GOLD_ORE) && wgr.getRandom().nextFloat() < 0.3F) {
                return wgr.getRandom().nextBoolean() ? Blocks.GOLD_ORE.defaultBlockState() : state;
            }
            return state;
        }
        RandomSource r = wgr.getRandom();
        if (r.nextFloat() < 0.02F) {
            if (pos.getY() < 0) {
                if (r.nextFloat() < 0.2F) {
                    return Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState();
                }
                if (r.nextFloat() < 0.12F) {
                    return Blocks.ANCIENT_DEBRIS.defaultBlockState();
                }
            } else {
                if (r.nextFloat() < 0.12F) {
                    return Blocks.GOLD_ORE.defaultBlockState();
                }
            }
        }
        if (pos.getY() < 0) {
            return r.nextBoolean() ? Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState() : Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState();
        }
        return r.nextBoolean() ? Blocks.EMERALD_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState();
    }
}
