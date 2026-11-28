package net.withol.cavemod.caves;

import net.minecraft.core.BlockPos;

public class KeyPoint {
    public BlockPos pos;
    public int groupID;
    public int maxMoreTunnels;

    KeyPoint(BlockPos pos, int groupID, int maxTunnels) {
        this.pos = pos;
        this.groupID = groupID;
        this.maxMoreTunnels = maxTunnels;
    }
}
