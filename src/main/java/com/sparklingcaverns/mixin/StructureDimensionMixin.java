package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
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
        Structure self = (Structure) (Object) this;
        Registry<Structure> reg = ctx.registryAccess().registryOrThrow(Registries.STRUCTURE);
        ResourceLocation id = reg.getKey(self);
        if (id == null || !"sparkling_caverns".equals(id.getNamespace()) || !"treasure_geode".equals(id.getPath())) {
            return;
        }
        if (!(ctx.heightAccessor() instanceof WorldGenRegion wgr)) {
            cir.setReturnValue(Optional.empty());
            return;
        }
        if (wgr.getLevel() == null) {
            return;
        }
        if (!wgr.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
