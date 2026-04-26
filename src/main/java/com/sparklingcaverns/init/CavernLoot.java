package com.sparklingcaverns.init;

import com.sparklingcaverns.SparklingCavernsMod;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CavernLoot {
    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, src) -> {
            if (entity.getType().getCategory() != MobCategory.MONSTER) {
                return;
            }
            if (!entity.level().dimension().equals(SparklingCavernsMod.CAVERN)) {
                return;
            }
            if (!(entity.level() instanceof ServerLevel sl)) {
                return;
            }
            RandomSource r = entity.getRandom();
            sl.addFreshEntity(new ItemEntity(
                    sl, entity.getX(), entity.getY(), entity.getZ(),
                    new ItemStack(Items.EMERALD, 1 + r.nextInt(2))));
            sl.addFreshEntity(new ItemEntity(
                    sl, entity.getX() + 0.1, entity.getY(), entity.getZ() + 0.1,
                    new ItemStack(Items.DIAMOND, 1 + r.nextInt(2))));
        });
    }
}
