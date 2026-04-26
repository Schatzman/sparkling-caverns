package com.sparklingcaverns.init;
import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.block.CavernPortalBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static CavernPortalBlock CAVERN_PORTAL;

    public static void register() {
        CAVERN_PORTAL = Registry.register(
                BuiltInRegistries.BLOCK,
                new ResourceLocation(SparklingCavernsMod.MOD_ID, "cavern_portal"),
                new CavernPortalBlock(
                        BlockBehaviour.Properties.copy(Blocks.NETHER_PORTAL)
                                .noCollission()
                                .strength(-1.0F)
                                .lightLevel(s -> 11)));
    }
}
