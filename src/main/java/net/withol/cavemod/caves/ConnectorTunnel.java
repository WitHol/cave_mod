package net.withol.cavemod.caves;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.withol.cavemod.util.CatmullRomSpline;
import net.withol.cavemod.util.PerlinSampler;

import java.util.ArrayList;
import java.util.List;

public class ConnectorTunnel {

    PerlinSampler thicknessNoise;
    List<Vec3> path;

    public ConnectorTunnel(RandomSource random, BlockPos begin, Vec3 begin_dir, BlockPos end, Vec3 end_dir) {
        path = generateBasicPath(random, 60, 25, begin, begin_dir, end, end_dir);
        thicknessNoise = new PerlinSampler(random, 0.015, 1.7, 2.3);
    }

    public void carve(Level level) {
        for (double t = 0; t < path.size()-3; t += 0.01) {
            Vec3 vec = CatmullRomSpline.point(
                    t%1,
                    path.get((int)t),
                    path.get((int)t+1),
                    path.get((int)t+2),
                    path.get((int)t+3)
            );
            Sphere.carve(level, vec, thicknessNoise.sample((int)vec.x, (int)vec.y, (int)vec.z));
        }
    }

    public static List<Vec3> generateBasicPath(RandomSource random, double curveGap, double curveSize, BlockPos A_, Vec3 dirA_, BlockPos Z_, Vec3 dirZ_) {
        Vec3 A = new Vec3(A_);
        Vec3 Z = new Vec3(Z_);
        Vec3 dirA = dirA_.normalize().scale(300);
        Vec3 dirZ = dirZ_.normalize().scale(300);

        Vec3 AZ = Z.subtract(A);
        double length = AZ.length();
        double n = (int)Math.round(length / curveGap) + 1;

        ArrayList<Vec3> path = new ArrayList<>();

        path.add(A.subtract(dirA));
        path.add(A);
        for (int i = 1; i < n; i++) {
            Vec3 P = (A.scale(n-i)).add(Z.scale(i)).scale(1/n);
            Vec3 R = randomVec(random).cross(AZ.normalize()).multiply(1,0.3,1).scale(curveSize);

            path.add(P.add(R));
        }
        path.add(Z);
        path.add(Z.subtract(dirZ));

        return path;
    }

    private static Vec3 randomVec(RandomSource random) {
        return new Vec3(random.nextDouble()-0.5, random.nextDouble()-0.5, random.nextDouble()-0.5).scale(2);
    }
}
