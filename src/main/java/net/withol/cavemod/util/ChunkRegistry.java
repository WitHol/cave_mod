package net.withol.cavemod.util;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;

public class ChunkRegistry {
    ArrayList<ArrayList<ArrayList<Boolean>>> chunks;

    int chunkSize;
    BlockPos cavePos;
    int caveSize;

    public ChunkRegistry(int chunkSize, BlockPos cavePos, int caveSize) {
        this.chunkSize = chunkSize;
        this.cavePos = cavePos;
        this.caveSize = caveSize;

        chunks = new ArrayList<>();
        for (int x = 0; x <= caveSize/chunkSize; x++) {
            chunks.add(new ArrayList<>());
            for (int y = 0; y <= 384/chunkSize; y++) {
                chunks.getLast().add(new ArrayList<Boolean>());
                for (int z = 0; z <= caveSize/chunkSize; z++) {
                    chunks.getLast().getLast().add(false);
                }
            }
        }
    }

    public void addPos(BlockPos pos, int width, int height) {
        int minX = Math.max(pos.getX()-width - cavePos.getX()+caveSize/2, 0) / chunkSize;
        int maxX = Math.min(pos.getX()+width - cavePos.getX()+caveSize/2, caveSize) / chunkSize;

        int minY = Math.max(pos.getY()-height + 256, 0) / chunkSize;
        int maxY = Math.min(pos.getY()+height + 256, 384) / chunkSize;

        int minZ = Math.max(pos.getZ()-width - cavePos.getZ()+caveSize/2, 0) / chunkSize;
        int maxZ = Math.min(pos.getZ()+width - cavePos.getZ()+caveSize/2, caveSize) / chunkSize;

        for (int x = minX; x <= maxX; x++) {
        for (int y = minY; y <= maxY; y++) {
        for (int z = minZ; z <= maxZ; z++) {
            BlockPos chunkPos = new BlockPos (
                x*chunkSize - chunkSize/2 - caveSize/2 + cavePos.getX(),
                y*chunkSize - chunkSize/2 - 256,
                z*chunkSize - chunkSize/2 - caveSize/2 + cavePos.getZ()
            );

            if (
                pow2(pos.getX()-chunkPos.getX()) + pow2(pos.getZ()-chunkPos.getX()) < pow2(width) ||
                Math.abs(pos.getY()-chunkPos.getY()) < height
            ) chunks.get(x).get(y).set(z, true);
        }}}
    }

    public boolean checkPos(BlockPos pos, int width, int height) {
        int minX = Math.max(pos.getX()-width - cavePos.getX()+caveSize/2, 0) / chunkSize;
        int maxX = Math.min(pos.getX()+width - cavePos.getX()+caveSize/2, caveSize) / chunkSize;

        int minY = Math.max(pos.getY()-height + 256, 0) / chunkSize;
        int maxY = Math.min(pos.getY()+height + 256, 384) / chunkSize;

        int minZ = Math.max(pos.getZ()-width - cavePos.getZ()+caveSize/2, 0) / chunkSize;
        int maxZ = Math.min(pos.getZ()+width - cavePos.getZ()+caveSize/2, caveSize) / chunkSize;

        for (int x = minX; x <= maxX; x++) {
        for (int y = minY; y <= maxY; y++) {
        for (int z = minZ; z <= maxZ; z++) {
            BlockPos chunkPos = new BlockPos (
                x*chunkSize - chunkSize/2 - caveSize/2 + cavePos.getX(),
                y*chunkSize - chunkSize/2 - 256,
                z*chunkSize - chunkSize/2 - caveSize/2 + cavePos.getZ()
            );

            if (
                chunks.get(x).get(y).get(z) && (
                    pow2(pos.getX()-chunkPos.getX()) + pow2(pos.getZ()-chunkPos.getX()) < pow2(width) ||
                    Math.abs(pos.getY()-chunkPos.getY()) < height
                )
            ) return false;
        }}}

        return true;
    }

    public double pow2(double a) {
        return a*a;
    }
}
