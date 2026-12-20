package decorativeaxolotlblocks.clothing;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.ArmorType;

/** The four pieces of axolotl clothing, each made from a piece of leather armour and a bucket of axolotl. */
public enum ClothingPiece implements StringRepresentable {
	HOOD("hood", ArmorType.HELMET, Items.LEATHER_HELMET),
	SWEATER("sweater", ArmorType.CHESTPLATE, Items.LEATHER_CHESTPLATE),
	PANTS("pants", ArmorType.LEGGINGS, Items.LEATHER_LEGGINGS),
	SLIPPERS("slippers", ArmorType.BOOTS, Items.LEATHER_BOOTS);

	public static final Codec<ClothingPiece> CODEC = StringRepresentable.fromEnum(ClothingPiece::values);

	private final String name;
	private final ArmorType armorType;
	private final Item leather;

	ClothingPiece(String name, ArmorType armorType, Item leather) {
		this.name = name;
		this.armorType = armorType;
		this.leather = leather;
	}

	@Override
	public String getSerializedName() {
		return name;
	}

	public ArmorType armorType() {
		return armorType;
	}

	/** The leather armour piece it is crafted from. */
	public Item leather() {
		return leather;
	}
}
