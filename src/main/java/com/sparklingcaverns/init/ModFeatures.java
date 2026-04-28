package com.sparklingcaverns.init;

import com.sparklingcaverns.SparklingCavernsMod;
import com.sparklingcaverns.worldgen.TreasureGeodeChestFeature;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
    public static Feature<NoneFeatureConfiguration> TREASURE_GEODE_CHESTS;

    private ModFeatures() {
    }

    public static void register() {
        TREASURE_GEODE_CHESTS = Registry.register(
                BuiltInRegistries.FEATURE,
                new ResourceLocation(SparklingCavernsMod.MOD_ID, "treasure_geode_chests"),
                new TreasureGeodeChestFeature(NoneFeatureConfiguration.CODEC));
    }
}
