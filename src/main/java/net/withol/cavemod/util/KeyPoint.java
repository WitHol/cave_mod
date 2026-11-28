package net.withol.cavemod.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public record KeyPoint(BlockPos pos, Vec3 dir, int groupID) {}
