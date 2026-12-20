package decorativeaxolotlblocks.heads;

import java.util.EnumMap;
import java.util.Map;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.block.AxolotlHeadBlock;
import decorativeaxolotlblocks.block.AxolotlHeadSlabBlock;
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
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/** Axolotl head building blocks, one per axolotl colour, made of wool. */
public final class AxolotlHeadBlocks {
	public static final Map<Axolotl.Variant, AxolotlHeadBlock> BLOCKS = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, StairBlock> STAIRS = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, AxolotlHeadSlabBlock> SLABS = new EnumMap<>(Axolotl.Variant.class);

	private AxolotlHeadBlocks() {
	}

	public static String name(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_head_block";
	}

	public static String stairsName(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_head_stairs";
	}

	public static String slabName(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_head_slab";
	}

	/** Like wool. */
	private static BlockBehaviour.Properties properties(ResourceKey<Block> key, Axolotl.Variant variant) {
		return BlockBehaviour.Properties.of()
			.setId(key)
			.mapColor(mapColor(variant))
			.instrument(NoteBlockInstrument.GUITAR)
			.strength(0.8F)
			.sound(SoundType.WOOL)
			.ignitedByLava();
	}

	private static <T extends Block> T register(String name, T block) {
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, DecorativeAxolotlBlocks.id(name));
		Registry.register(BuiltInRegistries.BLOCK, DecorativeAxolotlBlocks.id(name), block);
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		// Burns like wool.
		FlammableBlockRegistry.getDefaultInstance().add(block, 30, 60);
		return block;
	}

	private static ResourceKey<Block> key(String name) {
		return ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name));
	}

	public static MapColor mapColor(Axolotl.Variant variant) {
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
			AxolotlHeadBlock block = register(name(variant), new AxolotlHeadBlock(variant, properties(key(name(variant)), variant)));
			BLOCKS.put(variant, block);
			STAIRS.put(variant, register(stairsName(variant),
				new StairBlock(block.defaultBlockState(), properties(key(stairsName(variant)), variant))));
			SLABS.put(variant, register(slabName(variant), new AxolotlHeadSlabBlock(properties(key(slabName(variant)), variant))));
		}
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, DecorativeAxolotlBlocks.id("axolotl_head_blocks"), AxolotlHeadBlockRecipe.SERIALIZER);
	}
}
