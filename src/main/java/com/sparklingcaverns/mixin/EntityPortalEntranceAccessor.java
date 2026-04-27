package com.sparklingcaverns.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * {@code portalEntrancePos} is declared on {@link Entity}. A mixin targeting
 * {@link net.minecraft.server.level.ServerPlayer} cannot {@code @Shadow} it.
 */
@Mixin(Entity.class)
public interface EntityPortalEntranceAccessor {
    @Accessor("portalEntrancePos")
    BlockPos sparkling_caverns$getPortalEntrancePos();
}
