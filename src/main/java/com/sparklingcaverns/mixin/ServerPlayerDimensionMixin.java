package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.util.PortalLanding;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDimensionMixin {
    @Inject(method = "findDimensionEntryPoint", at = @At("RETURN"), cancellable = true)
    private void sc$adjustCavernExit(ServerLevel dest, CallbackInfoReturnable<PortalInfo> cir) {
        PortalInfo info = cir.getReturnValue();
        if (info == null) {
            return;
        }
        if (!dest.dimension().equals(SparklingCavernsMod.CAVERN)) {
            return;
        }
        Vec3 p = info.pos;
        Vec3 n = PortalLanding.nudgeCavernExit(dest, p);
        if (p.distanceToSqr(n) < 1e-4) {
            return;
        }
        cir.setReturnValue(new PortalInfo(n, info.speed, info.yRot, info.xRot));
    }
}
