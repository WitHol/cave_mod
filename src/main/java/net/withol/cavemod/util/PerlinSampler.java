package net.withol.cavemod.util;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

public class PerlinSampler {
    PerlinNoise noise;
    double frequency;
    double amplitude;
    double offset;

    public PerlinSampler(RandomSource random, double frequency, double amplitude, double offset) {
        this.noise = new PerlinNoise(random);
        this.frequency = frequency;
        this.amplitude = amplitude;
        this.offset = offset;
    }

    public double sample(int x, int z) {
        return offset + noise.get(x*frequency, z*frequency) * amplitude;
    }

    public double sample(int x, int y, int z) {
        return offset + noise.get((x+y)*frequency, z*frequency) * amplitude;
    }
}
