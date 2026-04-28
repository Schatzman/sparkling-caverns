package com.sparklingcaverns.mixin;

import com.sparklingcaverns.worldgen.CavernOreMutator;
import com.sparklingcaverns.worldgen.CavernWorldGenContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cavern dimension palette: replace vanilla "bulk rock" with emerald/diamond ores during worldgen.
 * <p>
 * TLS pairs with {@link ChunkAccessOreMixin} so {@link net.minecraft.world.level.chunk.ImposterProtoChunk} writes to
 * full {@link net.minecraft.world.level.chunk.LevelChunk}s are not skipped.
 */
@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {

    @Inject(method = "setBlock", at = @At("HEAD"))
    private void sc$tlsEnter(BlockPos pos, BlockState state, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
        CavernWorldGenContext.enterWorldGenRegionSetBlock((WorldGenRegion) (Object) this);
    }

    @Inject(method = "setBlock", at = @At("RETURN"))
    private void sc$tlsExit(CallbackInfoReturnable<Boolean> cir) {
        CavernWorldGenContext.exitWorldGenRegionSetBlock();
    }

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
