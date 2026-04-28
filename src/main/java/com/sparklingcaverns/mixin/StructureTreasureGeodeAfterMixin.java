package com.sparklingcaverns.mixin;

import com.sparklingcaverns.SparklingCavernsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(Structure.class)
public abstract class StructureTreasureGeodeAfterMixin {
    @Unique
    private static final ResourceLocation SC$EndCityTreasure = new ResourceLocation("minecraft", "chests/end_city_treasure");
    /** Padding beyond structure BB for the outer basalt shell. */
    @Unique
    private static final int SC$SHELL_PAD = 8;

    @Inject(
        method = "afterPlace",
        at = @At("TAIL")
    )
    private void sc$placeGeodeLoot(
        WorldGenLevel level,
        StructureManager sm,
        ChunkGenerator gen,
        RandomSource random,
        BoundingBox box,
        ChunkPos cpos,
        PiecesContainer pieces,
        CallbackInfo ci
    ) {
        ResourceLocation id = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey((Structure) (Object) this);
        if (id == null
            || !SparklingCavernsMod.MOD_ID.equals(id.getNamespace())
            || !"treasure_geode".equals(id.getPath())) {
            return;
        }
        if (!level.getLevel().dimension().equals(SparklingCavernsMod.CAVERN)) {
            return;
        }
        List<BlockPos> candidates = sc$collectFloorSpots(level, box);
        if (!candidates.isEmpty()) {
            sc$shuffle(candidates, random);
            int wantChests = 1 + random.nextInt(3);
            int nChests = Math.min(wantChests, candidates.size());
            List<BlockPos> lootChests = new ArrayList<>(nChests);
            for (int i = 0; i < nChests; i++) {
                BlockPos p = candidates.get(i);
                level.setBlock(p, Blocks.CHEST.defaultBlockState(), 3);
                RandomizableContainerBlockEntity.setLootTable(level, random, p, SC$EndCityTreasure);
                lootChests.add(p);
            }
            Set<BlockPos> lootSet = new HashSet<>(lootChests);
            BlockPos enderPos;
            if (candidates.size() > nChests) {
                enderPos = candidates.get(nChests);
            } else {
                enderPos = sc$seekEnderFallback(level, box, lootSet, random);
            }
            if (enderPos != null) {
                level.setBlock(enderPos, Blocks.ENDER_CHEST.defaultBlockState(), 3);
            }
        }
        sc$placeGeodeShell(level, box, random);
    }

    /**
     * Hollow ellipsoid shell (basalt → calcite → precious) so treasure geodes read clearly as geodes even if the
     * template is buried or clipped.
     */
    @Unique
    private static void sc$placeGeodeShell(WorldGenLevel level, BoundingBox box, RandomSource random) {
        BlockPos center = box.getCenter();
        double cx = center.getX() + 0.5;
        double cy = center.getY() + 0.5;
        double cz = center.getZ() + 0.5;
        double rx = box.getXSpan() * 0.5 + SC$SHELL_PAD;
        double ry = box.getYSpan() * 0.5 + SC$SHELL_PAD + 2.0;
        double rz = box.getZSpan() * 0.5 + SC$SHELL_PAD;

        int minX = box.minX() - SC$SHELL_PAD;
        int maxX = box.maxX() + SC$SHELL_PAD;
        int minY = box.minY() - SC$SHELL_PAD;
        int maxY = box.maxY() + SC$SHELL_PAD;
        int minZ = box.minZ() - SC$SHELL_PAD;
        int maxZ = box.maxZ() + SC$SHELL_PAD;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double dx = (x - cx) / rx;
                    double dy = (y - cy) / ry;
                    double dz = (z - cz) / rz;
                    double nd = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (nd < 0.58) {
                        continue;
                    }
                    if (nd > 1.02) {
                        continue;
                    }
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState cur = level.getBlockState(p);
                    if (sc$preserveForShell(level, p, cur)) {
                        continue;
                    }
                    BlockState place;
                    if (nd < 0.72) {
                        if (random.nextFloat() < 0.12F) {
                            place = Blocks.BUDDING_AMETHYST.defaultBlockState();
                        } else {
                            place = random.nextBoolean()
                                    ? Blocks.EMERALD_BLOCK.defaultBlockState()
                                    : Blocks.DIAMOND_BLOCK.defaultBlockState();
                        }
                    } else if (nd < 0.86) {
                        place = Blocks.CALCITE.defaultBlockState();
                    } else {
                        place = Blocks.SMOOTH_BASALT.defaultBlockState();
                    }
                    level.setBlock(p, place, 3);
                }
            }
        }
    }

    @Unique
    private static boolean sc$preserveForShell(WorldGenLevel level, BlockPos p, BlockState cur) {
        if (cur.is(Blocks.CHEST) || cur.is(Blocks.ENDER_CHEST)) {
            return true;
        }
        if (cur.is(Blocks.BARRIER) || cur.is(Blocks.STRUCTURE_VOID)) {
            return true;
        }
        if (cur.is(Blocks.JIGSAW)) {
            return true;
        }
        if (cur.hasBlockEntity()) {
            return true;
        }
        return false;
    }

    /**
     * When every shuffled floor candidate is used by loot chests, place the ender chest above a loot chest
     * (if air) or on any remaining valid floor in the box.
     */
    @Unique
    private static BlockPos sc$seekEnderFallback(
        WorldGenLevel level,
        BoundingBox box,
        Set<BlockPos> lootChests,
        RandomSource random
    ) {
        List<BlockPos> aboveLoot = new ArrayList<>();
        for (BlockPos c : lootChests) {
            BlockPos u = c.above();
            if (!box.isInside(u)) {
                continue;
            }
            if (!level.getBlockState(u).isAir() || lootChests.contains(u)) {
                continue;
            }
            if (sc$enderSupport(level, c)) {
                aboveLoot.add(u);
            }
        }
        sc$shuffle(aboveLoot, random);
        if (!aboveLoot.isEmpty()) {
            return aboveLoot.get(0);
        }
        List<BlockPos> spareFloors = sc$collectFloorSpots(level, box);
        spareFloors.removeIf(lootChests::contains);
        sc$shuffle(spareFloors, random);
        if (!spareFloors.isEmpty()) {
            return spareFloors.get(0);
        }
        return null;
    }

    @Unique
    private static boolean sc$enderSupport(ServerLevelAccessor level, BlockPos support) {
        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
    }

    @Unique
    private static List<BlockPos> sc$collectFloorSpots(WorldGenLevel level, BoundingBox box) {
        List<BlockPos> out = new ArrayList<>();
        for (int y = box.maxY(); y >= box.minY(); y--) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (sc$goodTopSolid(level, p)) {
                        out.add(p);
                    }
                }
            }
        }
        return out;
    }

    @Unique
    private static boolean sc$goodTopSolid(ServerLevelAccessor level, BlockPos p) {
        BlockState self = level.getBlockState(p);
        BlockState below = level.getBlockState(p.below());
        return self.isAir() && below.isFaceSturdy(level, p.below(), Direction.UP);
    }

    @Unique
    private static void sc$shuffle(List<BlockPos> list, RandomSource r) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            BlockPos a = list.get(i);
            list.set(i, list.get(j));
            list.set(j, a);
        }
    }
}
