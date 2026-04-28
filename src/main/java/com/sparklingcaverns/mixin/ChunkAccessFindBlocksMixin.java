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
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.BiConsumer;

/**
 * Noise-based chunk generation applies bulk block writes via {@link ChunkAccess#findBlocks}, which streams states into a
 * {@link BiConsumer} without going through {@link ChunkAccess#setBlockState} for each voxel. Mirror
 * {@link ChunkAccessOreMixin} so STONE/DEEPSLATE still get swapped in the cavern dimension.
 */
@Mixin(ChunkAccess.class)
public abstract class ChunkAccessFindBlocksMixin {

    @ModifyVariable(
            method = "findBlocks",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 1
    )
    private BiConsumer<BlockPos, BlockState> sc$mutFindBlocks(
            BiConsumer<BlockPos, BlockState> consumer
    ) {
        ChunkAccess self = (ChunkAccess) (Object) this;
        if (self instanceof LevelChunk && self.getStatus().isOrAfter(ChunkStatus.FULL)
                && !CavernWorldGenContext.inWorldGenRegionSetBlock()) {
            return consumer;
        }
        Level levelFromChunk = self instanceof LevelChunk ? ((LevelChunkLevelAccessor) (Object) self).sparkling$getLevel() : null;
        LevelHeightAccessor root = ((ChunkAccessHeightAccessor) (Object) self).sparkling$getLevelHeightAccessor();
        ResourceKey<Level> dimKey = CavernOreMutator.resolveDimensionKey(root, levelFromChunk);
        if (dimKey == null) {
            dimKey = CavernWorldGenContext.activeGenDimension();
        }
        if (dimKey == null || !dimKey.equals(SparklingCavernsMod.CAVERN)) {
            return consumer;
        }
        return (pos, state) -> {
            long salt = CavernOreMutator.heightAccessorSeed(root) ^ self.getPos().toLong() ^ pos.asLong();
            RandomSource rand = RandomSource.create(salt);
            BlockState mutated = CavernOreMutator.mutateChunkGen(state, pos, rand);
            consumer.accept(pos, mutated);
        };
    }
}
