package com.sparklingcaverns.portal;

import com.sparklingcaverns.init.ModBlocks;
import java.util.Optional;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Vanilla {@link net.minecraft.world.level.portal.PortalForcer} ties POI + placement to
 * {@link net.minecraft.world.level.block.Blocks#NETHER_PORTAL}. Cavern trips must resolve exits with
 * {@link ModBlocks#CAVERN_PORTAL} and matching ore frames so players are not dropped at nether portals.
 */
public final class CavernPortalTravel {
    private static final int SEARCH_RADIUS = 128;
    private static final int CREATE_RADIUS = 16;
    private static final BlockState FRAME_BLOCK = Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState();

    private CavernPortalTravel() {
    }

    public static Optional<BlockUtil.FoundRectangle> findPortalAround(
            ServerLevel level,
            BlockPos center,
            boolean shortRange,
            WorldBorder border
    ) {
        int horizontalRadius = shortRange ? 16 : SEARCH_RADIUS;
        PoiManager poi = level.getPoiManager();
        poi.ensureLoadedAndValid(level, center, horizontalRadius);
        BlockPos bestFound = null;
        double bestDist = Double.MAX_VALUE;
        int maxY = Math.min(level.getMaxBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight()) - 1;
        for (BlockPos.MutableBlockPos col : BlockPos.spiralAround(center, horizontalRadius, Direction.EAST, Direction.SOUTH)) {
            if (!border.isWithinBounds(col)) {
                continue;
            }
            int surface = Math.min(maxY, level.getHeight(Heightmap.Types.MOTION_BLOCKING, col.getX(), col.getZ()));
            int yHigh = Math.min(maxY, surface + 32);
            int yLow = Math.max(level.getMinBuildHeight(), surface - 64);
            for (int y = yHigh; y >= yLow; y--) {
                col.setY(y);
                BlockState st = level.getBlockState(col);
                if (!st.is(ModBlocks.CAVERN_PORTAL)) {
                    continue;
                }
                if (!border.isWithinBounds(col)) {
                    continue;
                }
                Direction.Axis axis = st.getValue(NetherPortalBlock.AXIS);
                Optional<BlockUtil.FoundRectangle> rect = rectangleFromPortalBlock(level, col.immutable(), axis, border);
                if (rect.isEmpty()) {
                    continue;
                }
                double d = center.distSqr(new BlockPos(col.getX(), y, col.getZ()));
                if (bestFound == null || d < bestDist) {
                    bestDist = d;
                    bestFound = col.immutable();
                }
            }
        }
        if (bestFound == null) {
            return Optional.empty();
        }
        level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(bestFound), 3, bestFound);
        BlockState st = level.getBlockState(bestFound);
        Direction.Axis axis = st.getValue(NetherPortalBlock.AXIS);
        return rectangleFromPortalBlock(level, bestFound, axis, border);
    }

    private static Optional<BlockUtil.FoundRectangle> rectangleFromPortalBlock(
            ServerLevel level,
            BlockPos portalBlock,
            Direction.Axis axis,
            WorldBorder border
    ) {
        BlockState template = level.getBlockState(portalBlock);
        BlockUtil.FoundRectangle rect = BlockUtil.getLargestRectangleAround(
                portalBlock,
                axis,
                21,
                Direction.Axis.Y,
                21,
                p -> level.getBlockState(p) == template
        );
        if (rect.axis1Size < 2 || rect.axis2Size < 3) {
            return Optional.empty();
        }
        if (!border.isWithinBounds(rect.minCorner)) {
            return Optional.empty();
        }
        return Optional.of(rect);
    }

    /**
     * Same placement strategy as {@link net.minecraft.world.level.portal.PortalForcer#createPortal}
     * but obsidian / nether portal blocks are swapped for cavern materials.
     */
    public static Optional<BlockUtil.FoundRectangle> createPortal(
            ServerLevel level,
            BlockPos target,
            Direction.Axis axis,
            WorldBorder border
    ) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        double best = -1.0;
        BlockPos bestPos = null;
        double fallback = -1.0;
        BlockPos fallbackPos = null;
        int maxY = Math.min(level.getMaxBuildHeight(), level.getMinBuildHeight() + level.getLogicalHeight()) - 1;
        BlockPos.MutableBlockPos scratchTarget = target.mutable();

        for (BlockPos.MutableBlockPos mpos : BlockPos.spiralAround(target, CREATE_RADIUS, Direction.EAST, Direction.SOUTH)) {
            int j = Math.min(maxY, level.getHeight(Heightmap.Types.MOTION_BLOCKING, mpos.getX(), mpos.getZ()));
            if (border.isWithinBounds(mpos) && border.isWithinBounds(mpos.move(direction, 1))) {
                mpos.move(direction.getOpposite(), 1);
                for (int y = j; y >= level.getMinBuildHeight(); y--) {
                    mpos.setY(y);
                    if (!canPortalReplaceBlock(level, mpos)) {
                        continue;
                    }
                    int topY = y;
                    while (y > level.getMinBuildHeight() && canPortalReplaceBlock(level, mpos.move(Direction.DOWN))) {
                        y--;
                    }
                    if (y + 4 <= maxY) {
                        int dz = topY - y;
                        if (dz <= 0 || dz >= 3) {
                            mpos.setY(y);
                            if (canHostFrame(level, border, mpos, scratchTarget, direction, 0)) {
                                double dist = target.distSqr(mpos);
                                if (canHostFrame(level, border, mpos, scratchTarget, direction, -1)
                                        && canHostFrame(level, border, mpos, scratchTarget, direction, 1)
                                        && (best == -1.0 || best > dist)) {
                                    best = dist;
                                    bestPos = mpos.immutable();
                                }
                                if (best == -1.0 && (fallback == -1.0 || fallback > dist)) {
                                    fallback = dist;
                                    fallbackPos = mpos.immutable();
                                }
                            }
                        }
                    }
                }
            }
        }

        if (best == -1.0 && fallback != -1.0) {
            bestPos = fallbackPos;
            best = fallback;
        }

        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        if (best == -1.0) {
            int o = Math.max(level.getMinBuildHeight() - -1, 70);
            int p = maxY - 9;
            if (p < o) {
                return Optional.empty();
            }
            bestPos = new BlockPos(target.getX(), Mth.clamp(target.getY(), o, p), target.getZ()).immutable();
            Direction dirPerp = direction.getClockWise();
            if (!border.isWithinBounds(bestPos)) {
                return Optional.empty();
            }
            for (int k = -1; k < 2; k++) {
                for (int lx = 0; lx < 2; lx++) {
                    for (int m = -1; m < 3; m++) {
                        BlockState place = m < 0 ? FRAME_BLOCK : Blocks.AIR.defaultBlockState();
                        mutableBlockPos.setWithOffset(
                                bestPos, lx * direction.getStepX() + k * dirPerp.getStepX(), m,
                                lx * direction.getStepZ() + k * dirPerp.getStepZ()
                        );
                        level.setBlockAndUpdate(mutableBlockPos, place);
                    }
                }
            }
        }

        for (int ox = -1; ox < 3; ox++) {
            for (int py = -1; py < 4; py++) {
                if (ox == -1 || ox == 2 || py == -1 || py == 3) {
                    mutableBlockPos.setWithOffset(bestPos, ox * direction.getStepX(), py, ox * direction.getStepZ());
                    level.setBlock(mutableBlockPos, FRAME_BLOCK, 3);
                }
            }
        }

        BlockState portal = ModBlocks.CAVERN_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, axis);
        for (int px = 0; px < 2; px++) {
            for (int j = 0; j < 3; j++) {
                mutableBlockPos.setWithOffset(bestPos, px * direction.getStepX(), j, px * direction.getStepZ());
                level.setBlock(mutableBlockPos, portal, 18);
            }
        }

        return Optional.of(new BlockUtil.FoundRectangle(bestPos.immutable(), 2, 3));
    }

    private static boolean canPortalReplaceBlock(ServerLevel level, BlockPos.MutableBlockPos pos) {
        BlockState st = level.getBlockState(pos);
        return st.canBeReplaced() && st.getFluidState().isEmpty();
    }

    private static boolean canHostFrame(
            ServerLevel level,
            WorldBorder border,
            BlockPos origin,
            BlockPos.MutableBlockPos scratch,
            Direction direction,
            int widthOffset
    ) {
        Direction dirPerp = direction.getClockWise();
        for (int j = -1; j < 3; j++) {
            for (int k = -1; k < 4; k++) {
                scratch.setWithOffset(
                        origin, direction.getStepX() * j + dirPerp.getStepX() * widthOffset, k,
                        direction.getStepZ() * j + dirPerp.getStepZ() * widthOffset
                );
                if (!border.isWithinBounds(scratch)) {
                    return false;
                }
                if (k < 0 && !level.getBlockState(scratch).isSolid()) {
                    return false;
                }
                if (k >= 0 && !canPortalReplaceBlock(level, scratch)) {
                    return false;
                }
            }
        }
        return true;
    }
}
