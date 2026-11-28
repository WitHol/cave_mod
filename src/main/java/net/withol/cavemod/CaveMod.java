package net.withol.cavemod;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import net.withol.cavemod.block.ModBlocks;
import net.withol.cavemod.creativetab.ModCreativeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CaveMod implements ModInitializer {
	public static final String MOD_ID = "cavemod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.registerModBlocks();
		ModCreativeTabs.registerModCreativeTabs();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
