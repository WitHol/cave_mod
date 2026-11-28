for file in biome/*; do
    sed -i 's/abcdefg/"minecraft:underwater_magma",\n      "minecraft:disk_sand",\n      "minecraft:disk_clay",\n      "minecraft:disk_gravel",/' $file
done
