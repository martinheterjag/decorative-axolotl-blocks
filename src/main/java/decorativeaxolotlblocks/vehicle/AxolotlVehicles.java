package decorativeaxolotlblocks.vehicle;

import java.util.EnumMap;
import java.util.Map;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MinecartItem;

/** Axolotl minecarts and axolotl boats, one of each per axolotl colour. */
public final class AxolotlVehicles {
	public static final Map<Axolotl.Variant, EntityType<AxolotlMinecart>> MINECARTS = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, EntityType<Boat>> BOATS = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, Item> MINECART_ITEMS = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, Item> BOAT_ITEMS = new EnumMap<>(Axolotl.Variant.class);

	private AxolotlVehicles() {
	}

	public static String minecartName(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_minecart";
	}

	public static String boatName(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_boat";
	}

	public static Item minecartItem(Axolotl.Variant variant) {
		return MINECART_ITEMS.get(variant);
	}

	public static void register() {
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			// Sizes and tracking ranges as for the vanilla minecart and boats.
			ResourceKey<EntityType<?>> minecartKey = ResourceKey.create(Registries.ENTITY_TYPE, DecorativeAxolotlBlocks.id(minecartName(variant)));
			EntityType<AxolotlMinecart> minecart = Registry.register(BuiltInRegistries.ENTITY_TYPE, minecartKey,
				EntityType.Builder.<AxolotlMinecart>of((type, level) -> new AxolotlMinecart(type, level, variant), MobCategory.MISC)
					.noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8).build(minecartKey));
			MINECARTS.put(variant, minecart);

			ResourceKey<EntityType<?>> boatKey = ResourceKey.create(Registries.ENTITY_TYPE, DecorativeAxolotlBlocks.id(boatName(variant)));
			EntityType<Boat> boat = Registry.register(BuiltInRegistries.ENTITY_TYPE, boatKey,
				EntityType.Builder.<Boat>of((type, level) -> new Boat(type, level, () -> BOAT_ITEMS.get(variant)), MobCategory.MISC)
					.noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(boatKey));
			BOATS.put(variant, boat);

			ResourceKey<Item> minecartItemKey = ResourceKey.create(Registries.ITEM, minecartKey.identifier());
			MINECART_ITEMS.put(variant, Registry.register(BuiltInRegistries.ITEM, minecartItemKey,
				new MinecartItem(minecart, new Item.Properties().setId(minecartItemKey).stacksTo(1))));
			ResourceKey<Item> boatItemKey = ResourceKey.create(Registries.ITEM, boatKey.identifier());
			BOAT_ITEMS.put(variant, Registry.register(BuiltInRegistries.ITEM, boatItemKey,
				new BoatItem(boat, new Item.Properties().setId(boatItemKey).stacksTo(1))));
		}
	}
}
