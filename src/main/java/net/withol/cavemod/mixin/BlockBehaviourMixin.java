package net.withol.cavemod.mixin;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.phys.Vec3;
import net.withol.cavemod.CaveMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {
    /**
     * @author WitHol
     * @reason Making deepslate blocks difficult to break from below
     */
    @Overwrite()
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        float destroySpeed = state.getDestroySpeed(level, pos);
        if (destroySpeed == -1.0f) {
            return 0.0f;
        }
        int modifier = player.hasCorrectToolForDrops(state) ? 30 : 100;

        if (Block.getId(state) != Block.getId(Blocks.DEEPSLATE.defaultBlockState())) {
            return player.getDestroySpeed(state) / destroySpeed / (float)modifier;
        }

        Vec3 B = new Vec3(pos.getX(),pos.getY(),pos.getZ()).add(0.5, 0.5, 0.5).subtract(player.getEyePosition());
        Vec3 d = Player.calculateViewVector(player.getXRot(), player.getYRot());

        double py = B.y - 0.5;
        double px = py / d.y * d.x;
        double pz = py / d.y * d.z;

        CaveMod.LOGGER.atInfo().log("B={} d={}", B, d);

        if (
            py >= 0 &&
            Math.abs(px - B.x) <= 0.5 &&
            Math.abs(pz - B.z) <= 0.5
        ) {
            return player.getDestroySpeed(state) / 4000;
        }

        return player.getDestroySpeed(state) / destroySpeed / (float)modifier;
    }
}
