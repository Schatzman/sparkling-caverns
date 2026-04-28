package com.sparklingcaverns;

import com.sparklingcaverns.client.CavernDimensionEffects;
import com.sparklingcaverns.init.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class SparklingCavernsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CAVERN_PORTAL, RenderType.translucent());
        DimensionRenderingRegistry.registerDimensionEffects(
                new ResourceLocation(SparklingCavernsMod.MOD_ID, "cavern"),
                new CavernDimensionEffects()
        );
    }
}
