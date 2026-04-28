package com.sparklingcaverns.mixin;

import com.sparklingcaverns.worldgen.CavernOreMutator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Cavern dimension palette: replace vanilla "bulk rock" with emerald/diamond ores during worldgen.
 * <p>
 * Complements {@link ChunkAccessOreMixin} for code paths that write directly to chunks.
 */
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
        return CavernOreMutator.mutateWorldGenRegion(wgr, state, pos);
    }
}
