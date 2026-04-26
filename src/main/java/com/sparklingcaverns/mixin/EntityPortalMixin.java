package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Entity.class)
public abstract class EntityPortalMixin {
    @Shadow
    protected BlockPos portalEntrancePos;

    @ModifyArg(
        method = "handleNetherPortal",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;getLevel(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/server/level/ServerLevel;"
        ),
        index = 0
    )
    private ResourceKey<Level> sc$cavernKey(ResourceKey<Level> key) {
        Entity e = (Entity) (Object) this;
        if (portalEntrancePos == null) {
            return key;
        }
        if (e.level().getBlockState(portalEntrancePos).is(ModBlocks.CAVERN_PORTAL)) {
            if (e.level().dimension() == Level.OVERWORLD) {
                return SparklingCavernsMod.CAVERN;
            }
            if (e.level().dimension().equals(SparklingCavernsMod.CAVERN)) {
                return Level.OVERWORLD;
            }
        }
        return key;
    }
}
