package com.sparklingcaverns;

import com.sparklingcaverns.init.CavernLoot;
import com.sparklingcaverns.init.ModBlocks;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public final class SparklingCavernsMod implements ModInitializer {
    public static final String MOD_ID = "sparkling_caverns";
    public static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("SparklingCaverns");
    public static final ResourceKey<Level> CAVERN = ResourceKey.create(
            Registries.DIMENSION,
            new ResourceLocation(MOD_ID, "sparkling_caverns")
    );

    @Override
    public void onInitialize() {
        ModBlocks.register();
        CavernLoot.register();
    }
}
