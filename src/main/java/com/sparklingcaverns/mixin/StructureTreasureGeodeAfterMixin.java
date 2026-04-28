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
    /** Outer sphere radius for the treasure geode rim (blocks). */
    @Unique
    private static final int SC$SHELL_RADIUS = 50;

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
     * Hollow shell of emerald/diamond blocks inside the structure {@link BoundingBox}, with radius capped so the
     * sphere lies mostly in writable/gen-loaded volume (avoids Swiss-cheese from {@code ensureCanWrite} on a huge R).
     */
    @Unique
    private static void sc$placeGeodeShell(WorldGenLevel level, BoundingBox box, RandomSource random) {
        BlockPos center = box.getCenter();
        double cx = center.getX() + 0.5;
        double cy = center.getY() + 0.5;
        double cz = center.getZ() + 0.5;
        int hx = (box.maxX() - box.minX() + 1) / 2;
        int hy = (box.maxY() - box.minY() + 1) / 2;
        int hz = (box.maxZ() - box.minZ() + 1) / 2;
        double halfDiag = Math.sqrt((double) hx * hx + (double) hy * hy + (double) hz * hz);
        int rCap = Math.max(8, (int) Math.floor(halfDiag + 2.0));
        int r = Math.min(SC$SHELL_RADIUS, rCap);
        int t = 1 + random.nextInt(3);
        double inner = r - t;

        int minX = Math.max(box.minX(), center.getX() - r);
        int maxX = Math.min(box.maxX(), center.getX() + r);
        int minY = Math.max(box.minY(), center.getY() - r);
        int maxY = Math.min(box.maxY(), center.getY() + r);
        int minZ = Math.max(box.minZ(), center.getZ() - r);
        int maxZ = Math.min(box.maxZ(), center.getZ() + r);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    double px = x + 0.5 - cx;
                    double py = y + 0.5 - cy;
                    double pz = z + 0.5 - cz;
                    double d = Math.sqrt(px * px + py * py + pz * pz);
                    if (d <= inner || d > r) {
                        continue;
                    }
                    BlockPos p = new BlockPos(x, y, z);
                    if (!level.ensureCanWrite(p)) {
                        continue;
                    }
                    BlockState cur = level.getBlockState(p);
                    if (sc$preserveForShell(level, p, cur)) {
                        continue;
                    }
                    BlockState place = random.nextBoolean()
                            ? Blocks.EMERALD_BLOCK.defaultBlockState()
                            : Blocks.DIAMOND_BLOCK.defaultBlockState();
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
