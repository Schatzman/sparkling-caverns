package com.sparklingcaverns.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public class CavernPortalBlock extends NetherPortalBlock {
    public CavernPortalBlock(Properties p) {
        super(p);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 4; ++i) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            int n = (int) (level.getGameTime() / 2L) + i;
            Vector3f from;
            Vector3f to;
            if (n % 2 == 0) {
                from = new Vector3f(0.0F, 0.9F, 0.75F);
                to = new Vector3f(0.1F, 0.3F, 0.25F);
            } else {
                from = new Vector3f(0.0F, 0.75F, 0.2F);
                to = new Vector3f(0.05F, 0.4F, 0.15F);
            }
            float s = 0.5F + 0.4F * random.nextFloat();
            level.addParticle(new DustColorTransitionOptions(from, to, s), x, y, z, 0.0, 0.0, 0.0);
        }
    }
}
