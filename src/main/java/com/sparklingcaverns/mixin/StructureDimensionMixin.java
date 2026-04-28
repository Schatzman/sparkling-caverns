package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Structure.class)
public abstract class StructureDimensionMixin {
    @Inject(
            method = "findValidGenerationPoint",
            at = @At("HEAD"),
            cancellable = true
    )
    private void sc$onlyCavern(
            Structure.GenerationContext ctx,
            CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir
    ) {
        Registry<Structure> reg = ctx.registryAccess().registryOrThrow(Registries.STRUCTURE);
        ResourceLocation id = reg.getKey((Structure) (Object) this);
        if (id == null || !SparklingCavernsMod.MOD_ID.equals(id.getNamespace()) || !"treasure_geode".equals(id.getPath())) {
            return;
        }
        ResourceKey<Level> dimKey = sc$resolveDimension(ctx);
        if (dimKey == null) {
            return;
        }
        if (!dimKey.equals(SparklingCavernsMod.CAVERN)) {
            cir.setReturnValue(Optional.empty());
        }
    }

    /**
     * {@link Structure.GenerationContext} may use {@link WorldGenRegion} during chunk generation
     * or {@link ServerLevel} (and other accessors) during validation / locate paths. Treating
     * every non-WGR accessor as invalid prevented treasure geodes from ever passing
     * {@code findValidGenerationPoint} and could wedge {@code /locate}.
     */
    private static ResourceKey<Level> sc$resolveDimension(Structure.GenerationContext ctx) {
        var ha = ctx.heightAccessor();
        if (ha instanceof WorldGenRegion wgr && wgr.getLevel() != null) {
            return wgr.getLevel().dimension();
        }
        if (ha instanceof ServerLevel sl) {
            return sl.dimension();
        }
        return null;
    }
}
