package net.withol.cavemod.caves;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.phys.Vec3;
import net.withol.cavemod.CaveMod;
import net.withol.cavemod.util.Pair;

import java.util.*;

public class HorizontalCavern {
    public static int N = 120;

    BlockPos pos;
    public ArrayList<Vec3> taken_dirs;
    public int[][] heightMap = new int[N+1][N+1];
    public int[][] floorMap = new int[N+1][N+1];

    public HorizontalCavern(BlockPos pos, RandomSource random) {
        this.pos = pos;

        this.taken_dirs = new ArrayList<>();

        double[][] noiseMap = genNoiseMap(random);
        noiseMap = eliminateBubbles(noiseMap);
        genHeightMap(noiseMap);
        genFloorMap(random);
    }

    public void carve(Level level) {
        for (int x = 0; x <= N; x++) {
            for (int z = 0; z <= N; z++) {
                for (int y = 0; y < this.heightMap[x][z]; y++) {
                    level.removeBlock(
                        pos.offset(x-N/2, y+this.floorMap[x][z], z-N/2),
                        false
                    );
                }
            }
        }
    }

    BlockPos lastGapInDir(Vec3 dir) {
        ArrayDeque<BlockPos> q = new ArrayDeque<>();

        double horizontalMagnitude = Math.sqrt(pow2(dir.x) + pow2(dir.z));
        Vec3 dir_ = dir.scale(1/horizontalMagnitude);
        for (int i = -N/2; i < N/2; i++) {
            int x = (int)Math.round(dir_.x * i);
            int z = (int)Math.round(dir_.z * i);

            if (heightMap[x+N/2][z+N/2] > 0) {
                q.add(pos.offset(x, floorMap[x+N/2][z+N/2]+2, z));
            }

            if (q.size() > 3) q.remove();
        }

        return q.peek();
    }

    private double[][] genNoiseMap(RandomSource random) {
        double[][] heightMap = new double[N+1][N+1];

        PerlinNoise noise = new PerlinNoise(random);

        for (int x = 0; x <= N; x++) {
            for (int z = 0; z <= N; z++) {
                double distVal = (1 - 4f/N*dist(x,z,N/2,N/2)) * 2;
                double noiseVal = noise.get(x/20.0, z/20.0) * 3;

                heightMap[x][z] = 0.1 + (distVal + noiseVal) / 5;
            }
        }

        return heightMap;
    }

    private double[][] eliminateBubbles(double[][] heightMap) {
        double[][] newMap = new double[N+1][N+1];

        Stack<Pair<Integer,Integer>> pairs = new Stack<>();
        pairs.push(new Pair<>(N/2,N/2));

        while (!pairs.isEmpty()) {
            Pair<Integer,Integer> pair = pairs.pop();
            int x = pair.a();
            int z = pair.b();

            if (x < 0 || N < x || z < 0 || N < z) continue;
            if (heightMap[x][z] <= 0 || newMap[x][z] > 0) continue;

            newMap[x][z] = heightMap[x][z];

            pairs.push(new Pair<>(x+1, z));
            pairs.push(new Pair<>(x-1, z));
            pairs.push(new Pair<>(x, z+1));
            pairs.push(new Pair<>(x, z-1));
        }

        return newMap;
    }

    private void genHeightMap(double[][] noiseMap) {
        for (int x = 0; x <= N; x++) {
            for (int z = 0; z <= N; z++) {
                if (noiseMap[x][z] <= 0) continue;
                int height = (int)(noiseMap[x][z] * 16 + 1.95);
                heightMap[x][z] = height;
            }
        }
    }

    private void genFloorMap(RandomSource random) {
        PerlinNoise floorNoise = new PerlinNoise(random);

        for (int x = 0; x <= N; x++) {
            for (int z = 0; z <= N; z++) {
                floorMap[x][z] = Math.round(floorNoise.get(x/20.0,z/20.0)*3);
            }
        }
}

    private static double dist(int xA, int yA, int xB, int yB) {
        return Math.sqrt(pow2(xA-xB) + pow2(yA-yB));
    }

    private static double pow2(double a) {
        return a*a;
    }
}
