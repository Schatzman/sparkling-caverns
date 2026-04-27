package com.sparklingcaverns.portal;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FrameValidator {
    public record ResolvedFrame(Direction.Axis axis, BlockPos minInside) {
    }

    public static ResolvedFrame findNear(BlockGetter level, BlockPos from) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    BlockPos t = from.offset(dx, dy, dz);
                    ResolvedFrame a = tryZ(level, t.getX(), t.getY(), t.getZ());
                    if (a != null) {
                        return a;
                    }
                    ResolvedFrame b = tryX(level, t.getX(), t.getY(), t.getZ());
                    if (b != null) {
                        return b;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isFrameOre(BlockState s) {
        return s.is(SparklingCavernsMod.CAVERN_PORTAL_FRAME);
    }

    private static boolean isInnerOk(BlockState s) {
        return s.isAir() || s.is(Blocks.CAVE_AIR) || s.is(Blocks.NETHER_PORTAL) || s.is(ModBlocks.CAVERN_PORTAL);
    }

    private static boolean frameOkZ(BlockGetter level, int a, int b, int z) {
        for (int u = 0; u < 4; u++) {
            for (int v = 0; v < 5; v++) {
                int x = a - 1 + u;
                int y = b - 1 + v;
                boolean inner = (u >= 1 && u <= 2) && (v >= 1 && v <= 3);
                BlockState st = level.getBlockState(new BlockPos(x, y, z));
                if (inner) {
                    if (!isInnerOk(st)) {
                        return false;
                    }
                } else if (!isFrameOre(st)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean frameOkX(BlockGetter level, int x, int b, int aZ) {
        for (int u = 0; u < 4; u++) {
            for (int v = 0; v < 5; v++) {
                int z = aZ - 1 + u;
                int y = b - 1 + v;
                boolean inner = (u >= 1 && u <= 2) && (v >= 1 && v <= 3);
                BlockState st = level.getBlockState(new BlockPos(x, y, z));
                if (inner) {
                    if (!isInnerOk(st)) {
                        return false;
                    }
                } else if (!isFrameOre(st)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static ResolvedFrame tryZ(BlockGetter level, int a, int b, int z) {
        if (frameOkZ(level, a, b, z)) {
            return new ResolvedFrame(Direction.Axis.Z, new BlockPos(a, b, z));
        }
        return null;
    }

    private static ResolvedFrame tryX(BlockGetter level, int x, int b, int aZ) {
        if (frameOkX(level, x, b, aZ)) {
            return new ResolvedFrame(Direction.Axis.X, new BlockPos(x, b, aZ));
        }
        return null;
    }
}
