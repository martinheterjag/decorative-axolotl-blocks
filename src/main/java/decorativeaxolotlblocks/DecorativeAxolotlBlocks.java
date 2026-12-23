package decorativeaxolotlblocks;

import decorativeaxolotlblocks.clothing.AxolotlClothing;
import decorativeaxolotlblocks.beds.AxolotlBeds;
import decorativeaxolotlblocks.cushions.AxolotlCushions;
import decorativeaxolotlblocks.chests.AxolotlChests;
import decorativeaxolotlblocks.dimension.AxolotlDimension;
import decorativeaxolotlblocks.dimension.AxolotlDimensionFeatures;
import decorativeaxolotlblocks.dimension.AxolotlDragons;
import decorativeaxolotlblocks.lanterns.AxolotlLanterns;
import decorativeaxolotlblocks.pots.AxolotlPots;
import decorativeaxolotlblocks.cacti.Axocacti;
import decorativeaxolotlblocks.mobs.AxolotlMobs;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import decorativeaxolotlblocks.vehicle.AxolotlVehicles;
import decorativeaxolotlblocks.vehicle.VehicleConversion;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class DecorativeAxolotlBlocks implements ModInitializer {
	public static final String MOD_ID = "decorative_axolotl_blocks";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.register();
		GlassFilling.register();
		AxolotlVehicles.register();
		VehicleConversion.register();
		AxolotlClothing.register();
		AxolotlHeadBlocks.register();
		AxolotlBeds.register();
		AxolotlCushions.register();
		AxolotlChests.register();
		AxolotlLanterns.register();
		AxolotlPots.register();
		Axocacti.register();
		AxolotlMobs.register();
		AxolotlDimension.register();
		AxolotlDimensionFeatures.register();
		AxolotlDragons.register();
	}
}
