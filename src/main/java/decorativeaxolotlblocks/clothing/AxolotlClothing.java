package decorativeaxolotlblocks.clothing;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Axolotl clothing: a hood, a sweater, pants and slippers in every axolotl colour. They protect
 * like leather armour. Wearing all four (of any colours) lets you hold your breath longer, like
 * Respiration III.
 */
public final class AxolotlClothing {
	public static final Map<ClothingPiece, Map<Axolotl.Variant, Item>> ITEMS = new EnumMap<>(ClothingPiece.class);
	private static final Map<Item, ClothingPiece> PIECES = new HashMap<>();
	private static final Identifier SET_BONUS = DecorativeAxolotlBlocks.id("axolotl_clothing_set");
	/** Same as Respiration III. */
	private static final double SET_OXYGEN_BONUS = 3.0;
	private static final int CHECK_INTERVAL = 20;

	private AxolotlClothing() {
	}

	public static String name(ClothingPiece piece, Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_" + piece.getSerializedName();
	}

	/** Equipment asset (and texture name) of a colour: {@code <variant>_axolotl}. */
	public static ResourceKey<EquipmentAsset> asset(Axolotl.Variant variant) {
		return ResourceKey.create(EquipmentAssets.ROOT_ID, DecorativeAxolotlBlocks.id(variant.getSerializedName() + "_axolotl"));
	}

	public static Item item(ClothingPiece piece, Axolotl.Variant variant) {
		return ITEMS.get(piece).get(variant);
	}

	public static boolean isClothing(Item item) {
		return PIECES.containsKey(item);
	}

	public static void register() {
		ArmorMaterial leather = ArmorMaterials.LEATHER;
		for (ClothingPiece piece : ClothingPiece.values()) {
			Map<Axolotl.Variant, Item> byVariant = new EnumMap<>(Axolotl.Variant.class);
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				ArmorMaterial material = new ArmorMaterial(leather.durability(), leather.defense(), leather.enchantmentValue(), leather.equipSound(),
					leather.toughness(), leather.knockbackResistance(), leather.repairIngredient(), asset(variant));
				ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DecorativeAxolotlBlocks.id(name(piece, variant)));
				Item item = Registry.register(BuiltInRegistries.ITEM, key,
					new Item(new Item.Properties().setId(key).humanoidArmor(material, piece.armorType())));
				byVariant.put(variant, item);
				PIECES.put(item, piece);
			}
			ITEMS.put(piece, byVariant);
		}
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, DecorativeAxolotlBlocks.id("axolotl_clothing"), AxolotlClothingRecipe.SERIALIZER);
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % CHECK_INTERVAL == 0) {
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					updateSetBonus(player);
				}
			}
		});
	}

	private static void updateSetBonus(ServerPlayer player) {
		AttributeInstance oxygen = player.getAttribute(Attributes.OXYGEN_BONUS);
		if (oxygen == null) {
			return;
		}
		boolean fullSet = isClothing(player.getItemBySlot(EquipmentSlot.HEAD).getItem())
			&& isClothing(player.getItemBySlot(EquipmentSlot.CHEST).getItem())
			&& isClothing(player.getItemBySlot(EquipmentSlot.LEGS).getItem())
			&& isClothing(player.getItemBySlot(EquipmentSlot.FEET).getItem());
		boolean hasBonus = oxygen.hasModifier(SET_BONUS);
		if (fullSet && !hasBonus) {
			oxygen.addTransientModifier(new AttributeModifier(SET_BONUS, SET_OXYGEN_BONUS, AttributeModifier.Operation.ADD_VALUE));
		} else if (!fullSet && hasBonus) {
			oxygen.removeModifier(SET_BONUS);
		}
	}
}
