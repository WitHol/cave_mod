package net.withol.cavemod.util;

import net.minecraft.world.phys.Vec3;

public class CatmullRomSpline {
    public static Vec3 point(double t, Vec3 P0, Vec3 P1, Vec3 P2, Vec3 P3) {
        Vec3 P0_ = P0.scale(-t + 2*t*t - t*t*t).scale(0.5);
        Vec3 P1_ = P1.scale(2 - 5*t*t + 3*t*t*t).scale(0.5);
        Vec3 P2_ = P2.scale(t + 4*t*t - 3*t*t*t).scale(0.5);
        Vec3 P3_ = P3.scale(-t*t + t*t*t).scale(0.5);

        Vec3 P = P0_.add(P1_).add(P2_).add(P3_);
        return P;
    }
}
