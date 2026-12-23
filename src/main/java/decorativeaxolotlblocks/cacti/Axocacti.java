package decorativeaxolotlblocks.cacti;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * The axocactus. Emptying a bucket of axolotl on a cactus turns the whole cactus, every block of it,
 * into an axocactus looking at the player. An axocactus can also be put in a flower pot.
 */
public final class Axocacti {
	public static AxocactusBlock AXOCACTUS;
	public static PottedAxocactusBlock POTTED_AXOCACTUS;

	private Axocacti() {
	}

	public static void register() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id("axocactus"));
		AXOCACTUS = Registry.register(BuiltInRegistries.BLOCK, key, new AxocactusBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CACTUS).setId(key)));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(AXOCACTUS, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));

		ResourceKey<Block> pottedKey = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id("potted_axocactus"));
		POTTED_AXOCACTUS = Registry.register(BuiltInRegistries.BLOCK, pottedKey,
			new PottedAxocactusBlock(AXOCACTUS, Blocks.flowerPotProperties().setId(pottedKey)));

		// Potting an axocactus by hand, like any plant, but with its face towards the player.
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			BlockPos pos = hit.getBlockPos();
			if (player.isSpectator() || !stack.is(AXOCACTUS.asItem()) || !level.getBlockState(pos).is(Blocks.FLOWER_POT)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				level.setBlockAndUpdate(pos, POTTED_AXOCACTUS.defaultBlockState().setValue(PottedAxocactusBlock.FACING, player.getDirection().getOpposite()));
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.awardStat(Stats.POT_FLOWER);
				stack.consume(1, player);
			}
			return InteractionResult.SUCCESS;
		});

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET) || !level.getBlockState(hit.getBlockPos()).is(Blocks.CACTUS)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				BlockPos pos = hit.getBlockPos();
				convert(level, pos, player.getDirection().getOpposite());
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Turns the cactus column through {@code pos} into an axocactus, keeping each block's age. */
	public static void convert(Level level, BlockPos pos, Direction facing) {
		BlockPos bottom = pos;
		while (level.getBlockState(bottom.below()).is(Blocks.CACTUS)) {
			bottom = bottom.below();
		}
		BlockPos top = pos;
		while (level.getBlockState(top.above()).is(Blocks.CACTUS)) {
			top = top.above();
		}
		for (BlockPos at = bottom; at.getY() <= top.getY(); at = at.above()) {
			BlockState state = AXOCACTUS.defaultBlockState()
				.setValue(CactusBlock.AGE, level.getBlockState(at).getValue(CactusBlock.AGE))
				.setValue(AxocactusBlock.FACING, facing)
				.setValue(AxocactusBlock.TOP, at.equals(top))
				.setValue(AxocactusBlock.BOTTOM, at.equals(bottom));
			// Without neighbour updates until the whole column is done, so no half of it breaks.
			level.setBlock(at, state, Block.UPDATE_CLIENTS);
		}
		for (BlockPos at = bottom; at.getY() <= top.getY(); at = at.above()) {
			level.updateNeighborsAt(at, AXOCACTUS, null);
		}
	}
}
