package com.sparklingcaverns.util;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class PortalLanding {
    private static final int SEARCH_VERTICAL = 128;

    public static Vec3 nudgeCavernExit(ServerLevel level, Vec3 pos) {
        if (!level.dimension().equals(SparklingCavernsMod.CAVERN)) {
            return pos;
        }
        int minY = level.getMinBuildHeight() + 2;
        int maxY = level.getMaxBuildHeight() - 2;
        int x = Mth.floor(pos.x);
        int z = Mth.floor(pos.z);
        int startY = Mth.clamp(Mth.floor(pos.y), minY, maxY);
        for (int y = startY; y >= minY; y--) {
            BlockPos feet = new BlockPos(x, y, z);
            if (isDryFooting(level, feet)) {
                return new Vec3(pos.x, y + 0.01, pos.z);
            }
        }
        for (int y = startY + 1; y <= Math.min(startY + SEARCH_VERTICAL, maxY); y++) {
            BlockPos feet = new BlockPos(x, y, z);
            if (isDryFooting(level, feet)) {
                return new Vec3(pos.x, y + 0.01, pos.z);
            }
        }
        int surf = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        int safeY = Mth.clamp(surf, minY, maxY);
        return new Vec3(pos.x, safeY, pos.z);
    }

    public static void nudgeCavernExit(Entity entity) {
        if (entity.level().isClientSide || !(entity.level() instanceof ServerLevel sl)) {
            return;
        }
        if (!sl.dimension().equals(SparklingCavernsMod.CAVERN)) {
            return;
        }
        Vec3 n = nudgeCavernExit(sl, entity.position());
        entity.setPos(n.x, n.y, n.z);
    }

    private static boolean isDryFooting(ServerLevel level, BlockPos feet) {
        if (feet.getY() < level.getMinBuildHeight() + 1 || feet.getY() >= level.getMaxBuildHeight() - 1) {
            return false;
        }
        if (!level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty()) {
            return false;
        }
        BlockState below = level.getBlockState(feet.below());
        return !below.getCollisionShape(level, feet.below()).isEmpty();
    }
}
