package com.sparklingcaverns.mixin;

import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * {@link ChunkAccess#getHeightAccessorForGeneration()} returns the chunk itself, not the {@link net.minecraft.server.level.ServerLevel}
 * (or {@link net.minecraft.server.level.WorldGenRegion}) from construction. Noise uses
 * {@link net.minecraft.world.level.chunk.ProtoChunk#setBlockState}; dimension/seed must come from the stored root accessor.
 */
@Mixin(ChunkAccess.class)
public interface ChunkAccessHeightAccessor {
    @Accessor("levelHeightAccessor")
    LevelHeightAccessor sparkling$getLevelHeightAccessor();
}
