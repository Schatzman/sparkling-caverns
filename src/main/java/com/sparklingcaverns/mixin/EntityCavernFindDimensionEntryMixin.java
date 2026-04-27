package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

/**
 * Nether portals run this logic only when source or destination is {@link Level#NETHER}.
 * Swapping in {@code sparkling_caverns:sparkling_caverns} for the nether level bypassed that branch
 * ({@code findDimensionEntryPoint} returned null).
 * <p>
 * <b>Important:</b> Do not use {@code @Invoker} for {@code getExitPortal}. That always calls
 * {@link Entity#getExitPortal}, which only searches for an existing portal. {@link net.minecraft.server.level.ServerPlayer}
 * overrides {@code getExitPortal} to {@code createPortal} when none exists; players must hit that override
 * or first-time travel yields no portal rectangle / broken placement (void).
 */
@Mixin(Entity.class)
public abstract class EntityCavernFindDimensionEntryMixin {
    @Shadow
    protected BlockPos portalEntrancePos;

    @Shadow
    protected abstract Optional<BlockUtil.FoundRectangle> getExitPortal(
            ServerLevel serverLevel, BlockPos blockPos, boolean bl, WorldBorder worldBorder
    );

    @Shadow
    protected abstract Vec3 getRelativePortalPosition(Direction.Axis axis, BlockUtil.FoundRectangle foundRectangle);

    /**
     * @author Sparkling Caverns
     * @reason Include cavern dimension in nether-portal entry resolution.
     */
    @Nullable
    @Overwrite
    public PortalInfo findDimensionEntryPoint(ServerLevel serverLevel) {
        Entity self = (Entity) (Object) this;
        boolean bl = self.level().dimension() == Level.END && serverLevel.dimension() == Level.OVERWORLD;
        boolean bl2 = serverLevel.dimension() == Level.END;
        if (!bl && !bl2) {
            boolean destNetherLike = serverLevel.dimension() == Level.NETHER
                    || serverLevel.dimension().equals(SparklingCavernsMod.CAVERN);
            boolean srcNetherLike = self.level().dimension() == Level.NETHER
                    || self.level().dimension().equals(SparklingCavernsMod.CAVERN);
            if (!srcNetherLike && !destNetherLike) {
                return null;
            }
            boolean bl3 = destNetherLike;
            WorldBorder worldBorder = serverLevel.getWorldBorder();
            double d = DimensionType.getTeleportationScale(self.level().dimensionType(), serverLevel.dimensionType());
            BlockPos blockPos2 = worldBorder.clampToBounds(self.getX() * d, self.getY(), self.getZ() * d);
            return this.getExitPortal(serverLevel, blockPos2, bl3, worldBorder)
                    .map(
                            foundRectangle -> {
                                BlockState blockState = self.level().getBlockState(this.portalEntrancePos);
                                Direction.Axis axis;
                                Vec3 vec3;
                                if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
                                    axis = blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS);
                                    BlockUtil.FoundRectangle foundRectangle2 = BlockUtil.getLargestRectangleAround(
                                            this.portalEntrancePos, axis, 21, Direction.Axis.Y, 21,
                                            blockPos -> self.level().getBlockState(blockPos) == blockState
                                    );
                                    vec3 = this.getRelativePortalPosition(axis, foundRectangle2);
                                } else {
                                    axis = Direction.Axis.X;
                                    vec3 = new Vec3(0.5, 0.0, 0.0);
                                }
                                return PortalShape.createPortalInfo(
                                        serverLevel, foundRectangle, axis, vec3, self,
                                        self.getDeltaMovement(), self.getYRot(), self.getXRot()
                                );
                            }
                    )
                    .orElse(null);
        } else {
            BlockPos blockPos;
            if (bl2) {
                blockPos = ServerLevel.END_SPAWN_POINT;
            } else {
                blockPos = serverLevel.getHeightmapPos(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, serverLevel.getSharedSpawnPos()
                );
            }
            return new PortalInfo(
                    new Vec3(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5),
                    self.getDeltaMovement(), self.getYRot(), self.getXRot()
            );
        }
    }
}
