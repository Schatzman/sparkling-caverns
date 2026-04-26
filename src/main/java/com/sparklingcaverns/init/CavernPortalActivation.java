package com.sparklingcaverns.init;

import com.sparklingcaverns.portal.FrameValidator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class CavernPortalActivation {
    private CavernPortalActivation() {
    }

    public static void tryFromItemEntity(ItemEntity item) {
        if (item.getItem().getItem() != Items.EMERALD_BLOCK) {
            return;
        }
        if (!(item.level() instanceof ServerLevel sl)) {
            return;
        }
        FrameValidator.ResolvedFrame fr = FrameValidator.findNear(sl, item.blockPosition());
        if (fr == null) {
            return;
        }
        int a = fr.minInside().getX();
        int b = fr.minInside().getY();
        int c = fr.minInside().getZ();
        Direction.Axis frameAx = fr.axis();
        // NetPortalBlock AXIS pairs with blockstate models: our blockstate maps axis=x -> ew (XY wall) and axis=z -> ns (YZ wall).
        Direction.Axis portalAxis = frameAx == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        for (int u = 0; u < 2; u++) {
            for (int v = 0; v < 3; v++) {
                BlockPos p = frameAx == Direction.Axis.Z
                        ? new BlockPos(a + u, b + v, c)
                        : new BlockPos(a, b + v, c + u);
                BlockState s = ModBlocks.CAVERN_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, portalAxis);
                sl.setBlock(p, s, 3);
            }
        }
        item.discard();
    }
}
