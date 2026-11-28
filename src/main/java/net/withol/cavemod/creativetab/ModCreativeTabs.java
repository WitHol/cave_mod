package net.withol.cavemod.creativetab;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.withol.cavemod.CaveMod;

public class ModCreativeTabs {
    public static final CreativeModeTab CAVE_MOD_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(CaveMod.MOD_ID, "cave_mod"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(Blocks.DEEPSLATE))
                    .title(Component.translatable("creativetab.cavemod.cave_mod"))
                    .displayItems((parameters, output) -> {})
                    .build()
    );

    public static void registerModCreativeTabs() {
        CaveMod.LOGGER.info("Registering Creative Mode Tabs for " + CaveMod.MOD_ID);
    }
}
