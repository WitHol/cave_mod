package net.withol.cavemod.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.withol.cavemod.CaveMod;

import java.util.function.Function;

public class ModBlocks {
    public static Block CAVE_CREATOR = registerBlock(
        "cave_creator",
        CaveCreatorBlock::new
    );

    public static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory) {
        final Identifier identifier = Identifier.fromNamespaceAndPath(CaveMod.MOD_ID, name);
        final ResourceKey<Block> resourceKey = ResourceKey.create(Registries.BLOCK, identifier);
        final Block block = factory.apply(BlockBehaviour.Properties.of().setId(resourceKey));

        registerBlockItem(name, block);
        return Registry.register(BuiltInRegistries.BLOCK, identifier, block);
    }

    public static void registerBlockItem(String name, Block block) {
        final Identifier identifier = Identifier.fromNamespaceAndPath(CaveMod.MOD_ID, name);
        final ResourceKey<Item> resourceKey = ResourceKey.create(Registries.ITEM, identifier);
        final BlockItem blockItem = new BlockItem(
            block,
            new Item.Properties()
                .useBlockDescriptionPrefix()
                .setId(resourceKey)
        );

        Registry.register(BuiltInRegistries.ITEM, identifier, blockItem);
    }

    public static void registerModBlocks() {
        CaveMod.LOGGER.atInfo().log("Registering mod blocks");
    }
}
