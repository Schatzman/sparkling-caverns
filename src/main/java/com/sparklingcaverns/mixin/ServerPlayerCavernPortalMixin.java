package com.sparklingcaverns.mixin;

import com.sparklingcaverns.init.ModBlocks;
import com.sparklingcaverns.portal.CavernPortalTravel;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * When {@link ServerPlayer#getExitPortal} falls through to {@link net.minecraft.world.level.portal.PortalForcer},
 * vanilla creates {@link net.minecraft.world.level.block.Blocks#NETHER_PORTAL}. Cavern entrances must instead
 * resolve and create {@link ModBlocks#CAVERN_PORTAL} exits.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerCavernPortalMixin {
    @Shadow protected BlockPos portalEntrancePos;

    private static final Logger LOGGER = LoggerFactory.getLogger("sparkling_caverns/portal_exit");

    @Inject(method = "getExitPortal", at = @At("HEAD"), cancellable = true)
    private void sc$cavernExitPortal(
            ServerLevel dest,
            BlockPos scaledPos,
            boolean isDestNether,
            WorldBorder border,
            CallbackInfoReturnable<Optional<BlockUtil.FoundRectangle>> cir
    ) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        BlockPos entrance = this.portalEntrancePos;
        if (entrance == null) {
            return;
        }
        BlockState st = self.level().getBlockState(entrance);
        if (!st.is(ModBlocks.CAVERN_PORTAL)) {
            return;
        }
        Direction.Axis axis = st.getValue(NetherPortalBlock.AXIS);
        Optional<BlockUtil.FoundRectangle> found = CavernPortalTravel.findPortalAround(dest, scaledPos, isDestNether, border);
        if (found.isPresent()) {
            cir.setReturnValue(found);
            cir.cancel();
            return;
        }
        Optional<BlockUtil.FoundRectangle> created = CavernPortalTravel.createPortal(dest, scaledPos, axis, border);
        if (created.isEmpty()) {
            LOGGER.error("Unable to create a cavern portal, likely target out of worldborder");
        }
        cir.setReturnValue(created);
        cir.cancel();
    }
}
