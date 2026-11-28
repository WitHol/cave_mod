package net.withol.cavemod.caves;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.withol.cavemod.util.PerlinSampler;

public class Chute {
    static PerlinSampler THICKNESS_NOISE = new PerlinSampler(RandomSource.create(), 0.02, 1.5, 2);
    static int KEY_POINT_GAP = 20;

    BlockPos pos;
    int height;
    public PerlinSampler noiseX;
    public PerlinSampler noiseZ;

    public Chute(RandomSource random, BlockPos pos) {
        this.noiseX = new PerlinSampler(random, 0.03, 12, 0);
        this.noiseZ = new PerlinSampler(random, 0.03, 12, 0);
        this.pos = pos;
        this.height = random.nextInt(60, 180);
    }

    public void carve(Level level) {
        for (int y = pos.getY(); y >= pos.getY()-height; y--) {
            double a = 1.0;
            if (pos.getY()-y <= 20) a = (pos.getY()-y) / 20.0;

            Sphere.carve(
                level,
                getExactPos(y),
                Chute.THICKNESS_NOISE.sample(pos.getX(), y, pos.getZ())
            );

            Sphere.carve(
                level,
                getExactPos(y).add(1.5, 0, 1),
                Chute.THICKNESS_NOISE.sample(pos.getX(), y, pos.getZ())
            );
        }
    }

    Vec3 getExactPos(int y) {
        double a = 1.0;
        if (pos.getY()-y <= 20) a = (pos.getY()-y) / 20.0;

        return new Vec3(
            pos.getX() + a*noiseX.sample(pos.getX(), y, pos.getZ()) + 1,
            y,
            pos.getZ() + a*noiseZ.sample(pos.getX(), y, pos.getZ()) + 1
        );
    }
}
