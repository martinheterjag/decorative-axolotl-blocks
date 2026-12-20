package decorativeaxolotlblocks.heads;

import java.util.EnumMap;
import java.util.Map;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.block.AxolotlHeadBlock;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/** Axolotl head building blocks, one per axolotl colour, made of wool. */
public final class AxolotlHeadBlocks {
	public static final Map<Axolotl.Variant, AxolotlHeadBlock> BLOCKS = new EnumMap<>(Axolotl.Variant.class);

	private AxolotlHeadBlocks() {
	}

	public static String name(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_head_block";
	}

	private static MapColor mapColor(Axolotl.Variant variant) {
		return switch (variant) {
			case LUCY -> MapColor.COLOR_PINK;
			case WILD -> MapColor.COLOR_BROWN;
			case GOLD -> MapColor.GOLD;
			case CYAN -> MapColor.COLOR_LIGHT_BLUE;
			case BLUE -> MapColor.COLOR_BLUE;
		};
	}

	public static void register() {
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name(variant)));
			// Like wool.
			AxolotlHeadBlock block = Registry.register(BuiltInRegistries.BLOCK, key, new AxolotlHeadBlock(variant, BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(mapColor(variant))
				.instrument(NoteBlockInstrument.GUITAR)
				.strength(0.8F)
				.sound(SoundType.WOOL)
				.ignitedByLava()));
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
			Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
			// Burns like wool.
			FlammableBlockRegistry.getDefaultInstance().add(block, 30, 60);
			BLOCKS.put(variant, block);
		}
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, DecorativeAxolotlBlocks.id("axolotl_head_blocks"), AxolotlHeadBlockRecipe.SERIALIZER);
	}
}
