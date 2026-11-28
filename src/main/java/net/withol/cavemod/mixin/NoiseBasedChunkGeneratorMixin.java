package net.withol.cavemod.mixin;

import net.minecraft.SharedConstants;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseBasedChunkGeneratorMixin {
    /**
     * @author WitHol
     * @reason Removing the lava ocean below y=-56
     */
    @Overwrite()
    private static Aquifer.FluidPicker createFluidPicker(NoiseGeneratorSettings settings) {
        if (SharedConstants.DEBUG_DISABLE_FLUID_GENERATION) {
            return (x, y, z) -> new Aquifer.FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());
        } else {
            return (x, y, z) -> new Aquifer.FluidStatus(settings.seaLevel(), settings.defaultFluid());
        }
    }
}
