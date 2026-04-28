package com.sparklingcaverns;

import com.sparklingcaverns.init.CavernLoot;
import com.sparklingcaverns.init.ModBlocks;
import com.sparklingcaverns.init.ModFeatures;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class SparklingCavernsMod implements ModInitializer {
    public static final String MOD_ID = "sparkling_caverns";
    public static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("sparkling_caverns");
    public static final ResourceKey<Level> CAVERN = ResourceKey.create(
            Registries.DIMENSION,
            new ResourceLocation(MOD_ID, "sparkling_caverns")
    );
    /** Valid frame blocks for cavern portals (overworld and cavern builds, incl. return home). */
    public static final TagKey<Block> CAVERN_PORTAL_FRAME = TagKey.create(
            Registries.BLOCK,
            new ResourceLocation(MOD_ID, "cavern_portal_frame")
    );

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModFeatures.register();
        CavernLoot.register();
    }
}
