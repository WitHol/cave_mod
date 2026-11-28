package net.withol.cavemod.caves;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Sphere {
    public static void carve(Level level, Vec3 pos, double radius) {
        int pseudo_radius = (int)Math.ceil(radius);
        Vec3i min_pos = new Vec3i(
            (int)Math.floor(pos.x),
            (int)Math.floor(pos.y),
            (int)Math.floor(pos.z)
        ).offset(-pseudo_radius, -pseudo_radius, -pseudo_radius);

        Vec3i max_pos = new Vec3i(
            (int)Math.ceil(pos.x),
            (int)Math.ceil(pos.y),
            (int)Math.ceil(pos.z)
        ).offset(pseudo_radius, pseudo_radius, pseudo_radius);

        for (int x = min_pos.getX(); x <= max_pos.getX(); x++) {
            for (int y = min_pos.getY(); y <= max_pos.getY(); y++) {
                for (int z = min_pos.getZ(); z <= max_pos.getZ(); z++) {
                    Vec3 diff = new Vec3(x, y, z).subtract(pos);

                    if (diff.lengthSqr() < pow2(radius)) {
                        level.removeBlock(new BlockPos(x,y,z), false);
                    }
                }
            }
        }
    }

    private static double pow2(double a) {
        return a*a;
    }
}
