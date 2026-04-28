package com.sparklingcaverns.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;

public final class TreasureGeodeChestFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceLocation END_CITY_TREASURE = new ResourceLocation("minecraft", "chests/end_city_treasure");
    private static final int SCAN_RADIUS_XZ = 18;
    private static final int SCAN_RADIUS_Y = 14;

    public TreasureGeodeChestFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!sc$hasPreciousGeodeNearby(level, origin)) {
            return false;
        }
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(
                origin.offset(-SCAN_RADIUS_XZ, -SCAN_RADIUS_Y, -SCAN_RADIUS_XZ),
                origin.offset(SCAN_RADIUS_XZ, SCAN_RADIUS_Y, SCAN_RADIUS_XZ))) {
            BlockPos pos = p.immutable();
            if (!level.getBlockState(pos).isAir()) {
                continue;
            }
            if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) {
                continue;
            }
            if (sc$nearPreciousShell(level, pos, 5)) {
                candidates.add(pos);
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        sc$shuffle(candidates, random);
        int chests = Math.min(candidates.size(), 1 + random.nextInt(3));
        for (int i = 0; i < chests; i++) {
            BlockPos pos = candidates.get(i);
            level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
            RandomizableContainerBlockEntity.setLootTable(level, random, pos, END_CITY_TREASURE);
        }
        if (candidates.size() > chests && random.nextBoolean()) {
            level.setBlock(candidates.get(chests), Blocks.ENDER_CHEST.defaultBlockState(), 3);
        }
        return true;
    }

    private static boolean sc$hasPreciousGeodeNearby(WorldGenLevel level, BlockPos origin) {
        int hits = 0;
        for (BlockPos p : BlockPos.betweenClosed(
                origin.offset(-SCAN_RADIUS_XZ, -SCAN_RADIUS_Y, -SCAN_RADIUS_XZ),
                origin.offset(SCAN_RADIUS_XZ, SCAN_RADIUS_Y, SCAN_RADIUS_XZ))) {
            if (sc$isPreciousShell(level.getBlockState(p))) {
                hits++;
                if (hits >= 8) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean sc$nearPreciousShell(WorldGenLevel level, BlockPos origin, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius), origin.offset(radius, radius, radius))) {
            if (sc$isPreciousShell(level.getBlockState(p))) {
                return true;
            }
        }
        return false;
    }

    private static boolean sc$isPreciousShell(BlockState state) {
        return state.is(Blocks.DIAMOND_BLOCK) || state.is(Blocks.EMERALD_BLOCK);
    }

    private static void sc$shuffle(List<BlockPos> list, RandomSource random) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            BlockPos tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
        }
    }
}
