package decorativeaxolotlblocks;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import decorativeaxolotlblocks.block.AxolotlGlassBlock;
import decorativeaxolotlblocks.block.AxolotlGlassBlockEntity;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public final class ModBlocks {
	/** Axolotl glass blocks per glass, indexed by variant; [0] = adult, [1] = baby. */
	public static final Map<CaseGlass, Map<Axolotl.Variant, AxolotlGlassBlock[]>> AXOLOTL_GLASS = new LinkedHashMap<>();
	public static final List<Block> ALL = new ArrayList<>();
	public static BlockEntityType<AxolotlGlassBlockEntity> AXOLOTL_GLASS_BLOCK_ENTITY;

	private ModBlocks() {
	}

	public static AxolotlGlassBlock get(CaseGlass glass, Axolotl.Variant variant, boolean baby) {
		return AXOLOTL_GLASS.get(glass).get(variant)[baby ? 1 : 0];
	}

	/** Block id, e.g. {@code glass_with_lucy_axolotl} or {@code red_stained_glass_with_baby_blue_axolotl}. */
	public static String name(CaseGlass glass, Axolotl.Variant variant, boolean baby) {
		return glass.glassName() + "_with_" + (baby ? "baby_" : "") + variant.getSerializedName() + "_axolotl";
	}

	/** Same behaviour as the vanilla glass block it is made from. */
	static BlockBehaviour.Properties glassProperties(CaseGlass glass) {
		return BlockBehaviour.Properties.of()
			.mapColor(glass.glassBlock().defaultMapColor())
			.instrument(NoteBlockInstrument.HAT)
			.strength(0.3F)
			.sound(SoundType.GLASS)
			.noOcclusion()
			.isValidSpawn((state, level, pos, type) -> false)
			.isRedstoneConductor((state, level, pos) -> false)
			.isSuffocating((state, level, pos) -> false)
			.isViewBlocking((state, level, pos, box) -> false);
	}

	public static void register() {
		for (CaseGlass glass : CaseGlass.ALL) {
			Map<Axolotl.Variant, AxolotlGlassBlock[]> byVariant = new EnumMap<>(Axolotl.Variant.class);
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				AxolotlGlassBlock[] pair = new AxolotlGlassBlock[2];
				for (int i = 0; i < 2; i++) {
					boolean baby = i == 1;
					pair[i] = register(name(glass, variant, baby), glass, variant, baby);
				}
				byVariant.put(variant, pair);
			}
			AXOLOTL_GLASS.put(glass, byVariant);
		}

		AXOLOTL_GLASS_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DecorativeAxolotlBlocks.id("axolotl_glass"),
			new BlockEntityType<>(AxolotlGlassBlockEntity::new, Set.copyOf(ALL)));

		CreativeModeTab tab = FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.decorative_axolotl_blocks"))
			.icon(() -> new ItemStack(get(CaseGlass.CLEAR, Axolotl.Variant.LUCY, false)))
			.displayItems((params, output) -> ALL.forEach(output::accept))
			.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DecorativeAxolotlBlocks.id("axolotl_glass"), tab);
	}

	private static AxolotlGlassBlock register(String name, CaseGlass glass, Axolotl.Variant variant, boolean baby) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name));
		AxolotlGlassBlock block = Registry.register(BuiltInRegistries.BLOCK, blockKey,
			new AxolotlGlassBlock(glassProperties(glass).setId(blockKey), glass, variant, baby));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, DecorativeAxolotlBlocks.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		ALL.add(block);
		return block;
	}
}
