package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.worldgen.CavernOreMutator;
import com.sparklingcaverns.worldgen.CavernWorldGenContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Catches {@link ChunkAccess#setBlockState} paths (noise, ImposterProtoChunk forwarding to full LevelChunks).
 * Skips gameplay updates on FULL chunks unless we are inside {@link net.minecraft.server.level.WorldGenRegion#setBlock}.
 */
@Mixin({ProtoChunk.class, LevelChunk.class})
public abstract class ChunkAccessOreMixin {

    @ModifyVariable(
            method = "setBlockState",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 1
    )
    private BlockState sc$mutOresChunk(BlockState state, BlockPos pos) {
        ChunkAccess self = (ChunkAccess) (Object) this;
        if (self instanceof LevelChunk && self.getStatus().isOrAfter(ChunkStatus.FULL)
                && !CavernWorldGenContext.inWorldGenRegionSetBlock()) {
            return state;
        }
        Level levelFromChunk = self instanceof LevelChunk ? ((LevelChunkLevelAccessor) (Object) self).sparkling$getLevel() : null;
        LevelHeightAccessor root = ((ChunkAccessHeightAccessor) (Object) self).sparkling$getLevelHeightAccessor();
        ResourceKey<Level> dimKey = CavernOreMutator.resolveDimensionKey(root, levelFromChunk);
        if (dimKey == null) {
            dimKey = CavernWorldGenContext.activeGenDimension();
        }
        if (dimKey == null || !dimKey.equals(SparklingCavernsMod.CAVERN)) {
            return state;
        }
        long salt = CavernOreMutator.heightAccessorSeed(root) ^ self.getPos().toLong() ^ pos.asLong();
        RandomSource rand = RandomSource.create(salt);
        return CavernOreMutator.mutateChunkGen(state, pos, rand);
    }
}
