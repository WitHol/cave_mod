package net.withol.cavemod.caves;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.withol.cavemod.CaveMod;
import net.withol.cavemod.util.CatmullRomSpline;
import net.withol.cavemod.util.ChunkRegistry;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;

public class Cave {
    public static int CHUNK_SIZE = 20;
    public static int CAVE_SIZE = 400;
    public static int MIN_Y = -250;
    public static int MAX_Y = 30;

    public static void carve(Level level, BlockPos pos) {
        RandomSource random = RandomSource.create();

        ChunkRegistry chunks = new ChunkRegistry(CHUNK_SIZE, pos, CAVE_SIZE);
        ArrayList<HorizontalCavern> horizontalCaverns = new ArrayList<>();
        ArrayList<KeyPoint> keyPoints = new ArrayList<>();

        CaveMod.LOGGER.atInfo().log("A");

        // Horizontal caverns
        for (int i = 0; i < 10;) {
            BlockPos pos_ = randomPos(pos, random, CAVE_SIZE, MIN_Y, MAX_Y);
            HorizontalCavern cavern = new HorizontalCavern(pos_, random);

            if (!chunks.checkPos(pos_, 120, 30)) continue;
            chunks.addPos(pos_, 120, 30);

            horizontalCaverns.add(cavern);
            cavern.carve(level);
            i++;
        }
        CaveMod.LOGGER.atInfo().log("B");

        // Chutes
        for (int i = 0; i < 15;) {
            CaveMod.LOGGER.atInfo().log("B1");
            BlockPos pos_ = randomPos(pos, random, CAVE_SIZE, MIN_Y, MAX_Y);
            Chute chute = new Chute(random, pos_);

            CaveMod.LOGGER.atInfo().log("B2");
            if (!chunks.checkPos(pos_, 20, chute.height)) continue;
            chunks.addPos(
                pos_.offset(0, chute.height/2, 0),
                20,
                chute.height
            );

            CaveMod.LOGGER.atInfo().log("B3");
            int n = chute.height / Chute.KEY_POINT_GAP;
            for (int j = 0; j <= n; j++) {
                keyPoints.add(new KeyPoint(
                    vecToPos(chute.getExactPos(
                        pos_.getY() - chute.height * j / n
                    )),
                    random.nextInt(),
                    1
                ));
            }
            CaveMod.LOGGER.atInfo().log("B4");

            chute.carve(level);
            i++;
        }

        CaveMod.LOGGER.atInfo().log("C");
        ArrayList<ConnectorTunnel> tunnels = new ArrayList<>();
        for (int i = 0; i < horizontalCaverns.size(); i++) {
            for (int j = i+1; j < horizontalCaverns.size(); j++) {
                ConnectorTunnel tunnel = try_connect(random, horizontalCaverns.get(i), horizontalCaverns.get(j));
                if (tunnel != null) {
                    tunnels.add(tunnel);
                    tunnel.carve(level);
                }
            }
        }
        for (int i = 0; i < keyPoints.size(); i++) {
            for (int j = i+1; j < keyPoints.size(); j++) {
                ConnectorTunnel tunnel = try_connect(random, keyPoints.get(i), keyPoints.get(j));
                if (tunnel != null) {
                    tunnels.add(tunnel);
                    tunnel.carve(level);
                }
            }
        }
        for (int i = 0; i < horizontalCaverns.size(); i++) {
            for (int j = i+1; j < keyPoints.size(); j++) {
                ConnectorTunnel tunnel = try_connect(random, horizontalCaverns.get(i), keyPoints.get(j));
                if (tunnel != null) {
                    tunnels.add(tunnel);
                    tunnel.carve(level);
                }
            }
        }

        CaveMod.LOGGER.atInfo().log("D");
        for (ConnectorTunnel tunnel : tunnels) {
            int groupID = random.nextInt();
            for (int t = 0; t < tunnel.path.size()-3; t += 1) {
                Vec3 vec = CatmullRomSpline.point(
                    0.5,
                    tunnel.path.get(t),
                    tunnel.path.get(t+1),
                    tunnel.path.get(t+2),
                    tunnel.path.get(t+3)
                );

                keyPoints.add(new KeyPoint(
                    vecToPos(vec),
                    groupID,
                    1
                ));
            }
        }

        CaveMod.LOGGER.atInfo().log("E");
        for (int i = 0; i < keyPoints.size(); i++) {
            for (int j = i+1; j < keyPoints.size(); j++) {
                ConnectorTunnel tunnel = try_connect(random, keyPoints.get(i), keyPoints.get(j));
                if (tunnel != null) {
                    tunnel.carve(level);
                }
            }
        }
        for (int i = 0; i < horizontalCaverns.size(); i++) {
            for (int j = i+1; j < keyPoints.size(); j++) {
                ConnectorTunnel tunnel = try_connect(random, horizontalCaverns.get(i), keyPoints.get(j));
                if (tunnel != null) {
                    tunnel.carve(level);
                }
            }
        }
        CaveMod.LOGGER.atInfo().log("F");
    }

    @Nullable
    private static ConnectorTunnel try_connect(RandomSource random, HorizontalCavern a, HorizontalCavern b) {
        Vec3 v = new Vec3(b.pos.subtract(a.pos)).normalize();
        for (Vec3 i : a.taken_dirs) if (areVectorsSimilar(i,v)) return null;
        for (Vec3 i : b.taken_dirs) if (areVectorsSimilar(i,v)) return null;

        BlockPos a_pos = a.lastGapInDir(v);
        BlockPos b_pos = b.lastGapInDir(v.reverse());
        double horizontal_dist = Math.sqrt(
            pow2(a_pos.getX() - b_pos.getX()) +
            pow2(a_pos.getZ() - b_pos.getZ())
        );
        double vertical_dist = Math.abs(a_pos.getY() - b_pos.getY());
        double score = 1 - 2*vertical_dist/horizontal_dist - 0.002*horizontal_dist;

        if (score < 0) return null;

        a.taken_dirs.add(v);
        b.taken_dirs.add(v.reverse());
        return new ConnectorTunnel(random, a_pos, Vec3.ZERO, b_pos, Vec3.ZERO);
    }

    @Nullable
    private static ConnectorTunnel try_connect(RandomSource random, KeyPoint a, KeyPoint b) {
        if (a.groupID == b.groupID) return null;
        if (a.maxMoreTunnels <= 0) return null;
        if (b.maxMoreTunnels <= 0) return null;

        double horizontal_dist = Math.sqrt(
                pow2(a.pos.getX() - b.pos.getX()) +
                        pow2(a.pos.getZ() - b.pos.getZ())
        );
        double vertical_dist = Math.abs(a.pos.getY() - b.pos.getY());
        double score = 1 - 2*vertical_dist/horizontal_dist - 0.005*horizontal_dist;

        if (score < 0) return null;

        a.maxMoreTunnels--;
        b.maxMoreTunnels--;
        return new ConnectorTunnel(random, a.pos, Vec3.ZERO, b.pos, Vec3.ZERO);
    }

    @Nullable
    private static ConnectorTunnel try_connect(RandomSource random, HorizontalCavern a, KeyPoint b) {
        Vec3 v = new Vec3(b.pos.subtract(a.pos)).normalize();
        for (Vec3 i : a.taken_dirs) if (areVectorsSimilar(i,v)) return null;
        if (b.maxMoreTunnels <= 0) return null;

        BlockPos a_pos = a.lastGapInDir(v);
        double horizontal_dist = Math.sqrt(
            pow2(a_pos.getX() - b.pos.getX()) +
            pow2(a_pos.getZ() - b.pos.getZ())
        );
        double vertical_dist = Math.abs(a_pos.getY() - b.pos.getY());
        double score = 1 - 2*vertical_dist/horizontal_dist - 0.002*horizontal_dist;

        if (score < 0) return null;

        a.taken_dirs.add(v);
        b.maxMoreTunnels--;
        return new ConnectorTunnel(random, a_pos, Vec3.ZERO, b.pos, Vec3.ZERO);
    }

    private static BlockPos randomPos(BlockPos pos, RandomSource random, int horizontalRange, int minY, int maxY) {
        return pos.offset(
                random.nextInt(-horizontalRange/2, horizontalRange/2),
                0,
                random.nextInt(-horizontalRange/2,horizontalRange/2)
        ).atY(random.nextInt(minY, maxY));
    }

    private static double pow2(double a) {
        return a*a;
    }

    private static BlockPos vecToPos(Vec3 a) {
        return new BlockPos(
            (int)Math.round(a.x),
            (int)Math.round(a.y),
            (int)Math.round(a.z)
        );
    }

    private static boolean areVectorsSimilar(Vec3 a, Vec3 b) {
        return a.dot(b) / a.length() / b.length() > 0.9;
    }
}
