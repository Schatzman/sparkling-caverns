package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.worldgen.CavernOreMutator;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorOreMixin {
    @Unique
    private static final ThreadLocal<ChunkAccess> SC$NOISE_FILL_CHUNK = new ThreadLocal<>();

    @Inject(method = "doFill", at = @At("HEAD"))
    private void sc$enterNoiseFill(
            Blender blender,
            StructureManager structureManager,
            RandomState randomState,
            ChunkAccess chunk,
            int minCellY,
            int cellCountY,
            CallbackInfoReturnable<ChunkAccess> cir
    ) {
        SC$NOISE_FILL_CHUNK.set(chunk);
    }

    @Inject(method = "doFill", at = @At("RETURN"))
    private void sc$exitNoiseFill(
            Blender blender,
            StructureManager structureManager,
            RandomState randomState,
            ChunkAccess chunk,
            int minCellY,
            int cellCountY,
            CallbackInfoReturnable<ChunkAccess> cir
    ) {
        SC$NOISE_FILL_CHUNK.remove();
    }

    @Redirect(
            method = "doFill",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private BlockState sc$mutateNoiseSectionWrite(
            LevelChunkSection section,
            int x,
            int y,
            int z,
            BlockState state,
            boolean useLocks
    ) {
        ChunkAccess chunk = SC$NOISE_FILL_CHUNK.get();
        if (chunk == null) {
            return section.setBlockState(x, y, z, state, useLocks);
        }
        LevelHeightAccessor root = ((ChunkAccessHeightAccessor) (Object) chunk).sparkling$getLevelHeightAccessor();
        ResourceKey<Level> dimKey = CavernOreMutator.resolveDimensionKey(root, null);
        if (dimKey == null || !dimKey.equals(SparklingCavernsMod.CAVERN)) {
            return section.setBlockState(x, y, z, state, useLocks);
        }
        long salt = CavernOreMutator.heightAccessorSeed(root) ^ chunk.getPos().toLong() ^ ((long) x << 8) ^ ((long) y << 4) ^ z;
        BlockState mutated = CavernOreMutator.mutateChunkGen(state, new BlockPos(x, y, z), RandomSource.create(salt));
        return section.setBlockState(x, y, z, mutated, useLocks);
    }
}
