package decorativeaxolotlblocks.dimension;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * The Axolotl Dimension and the portal to it. The portal is built like a nether portal, from axolotl
 * head blocks of any colour, and lit by emptying a bucket of axolotl into it. The dimension itself
 * (terrain, forest, rivers, ores) is data: see tools/generate_resources.py.
 */
public final class AxolotlDimension {
	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, DecorativeAxolotlBlocks.id("axolotl_dimension"));
	public static final TagKey<Block> PORTAL_FRAME = TagKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id("axolotl_portal_frame"));
	public static final ResourceKey<PoiType> PORTAL_POI = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, DecorativeAxolotlBlocks.id("axolotl_portal"));
	public static AxolotlPortalBlock PORTAL;
	/** Stone with an axolotl cut into it: the Axolotl Dimension's stone, and craftable from chiseled stone bricks. */
	public static Block CHISELED_STONE;

	private AxolotlDimension() {
	}

	public static void register() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id("axolotl_portal"));
		PORTAL = Registry.register(BuiltInRegistries.BLOCK, key, new AxolotlPortalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_PORTAL).setId(key)));
		PoiHelper.register(PORTAL_POI.identifier(), 0, 1, PORTAL);
		ResourceKey<Block> stoneKey = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id("axolotl_chiseled_stone"));
		CHISELED_STONE = Registry.register(BuiltInRegistries.BLOCK, stoneKey, new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.CHISELED_STONE_BRICKS).setId(stoneKey)));
		ResourceKey<Item> stoneItemKey = ResourceKey.create(Registries.ITEM, stoneKey.identifier());
		Registry.register(BuiltInRegistries.ITEM, stoneItemKey, new BlockItem(CHISELED_STONE, new Item.Properties().setId(stoneItemKey).useBlockDescriptionPrefix()));

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET) || !level.getBlockState(hit.getBlockPos()).is(PORTAL_FRAME)) {
				return InteractionResult.PASS;
			}
			BlockPos inside = hit.getBlockPos().relative(hit.getDirection());
			if (!level.getBlockState(inside).isAir()) {
				return InteractionResult.PASS;
			}
			Direction.Axis preferred = player.getDirection().getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
			var shape = AxolotlPortalShape.findEmpty(level, inside, preferred);
			if (shape.isEmpty()) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				shape.get().createPortalBlocks(level);
				level.playSound(null, inside, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.playSound(null, inside, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.4F, 1.4F);
				level.gameEvent(player, GameEvent.BLOCK_PLACE, inside);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Trunks and crowns of the dimension's trees, which a new portal is built under, not on. */
	static boolean isTreeBlock(BlockState state) {
		return state.is(AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.WILD)) || state.is(AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.GOLD));
	}
}
