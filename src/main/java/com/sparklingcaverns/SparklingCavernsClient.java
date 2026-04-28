package com.sparklingcaverns;

import com.sparklingcaverns.init.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public final class SparklingCavernsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CAVERN_PORTAL, RenderType.translucent());
        // Dimension effects for sparkling_caverns:cavern are applied via CavernDimensionEffectsForTypeMixin (init order safe).
    }
}
