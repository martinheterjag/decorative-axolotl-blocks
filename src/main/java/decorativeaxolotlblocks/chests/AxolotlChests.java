package decorativeaxolotlblocks.chests;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Axolotl chests. Sneaking and using a bucket of axolotl on a chest turns it into an axolotl chest
 * in the axolotl's colour, keeping what was in it. A double chest is split: the half you clicked
 * becomes the axolotl chest, the other half a single chest with its own half of the contents.
 */
public final class AxolotlChests {
	public static final Map<Axolotl.Variant, AxolotlChestBlock> BLOCKS = new EnumMap<>(Axolotl.Variant.class);
	public static BlockEntityType<AxolotlChestBlockEntity> BLOCK_ENTITY;

	private AxolotlChests() {
	}

	public static String name(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_chest";
	}

	public static void register() {
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name(variant)));
			// Soft like the head blocks, but as hard to break as a chest.
			AxolotlChestBlock block = Registry.register(BuiltInRegistries.BLOCK, key, new AxolotlChestBlock(variant, BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(AxolotlHeadBlocks.mapColor(variant))
				.strength(2.5F)
				.sound(SoundType.WOOL)
				.ignitedByLava()));
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
			Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
			BLOCKS.put(variant, block);
		}
		BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DecorativeAxolotlBlocks.id("axolotl_chest"),
			new BlockEntityType<>(AxolotlChestBlockEntity::new, Set.copyOf(BLOCKS.values())));

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			// Only while sneaking: otherwise the chest opens as usual.
			if (player.isSpectator() || !player.isSecondaryUseActive() || !stack.is(Items.AXOLOTL_BUCKET)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			boolean chest = state.is(Blocks.CHEST);
			if (!chest && !(state.getBlock() instanceof AxolotlChestBlock)) {
				return InteractionResult.PASS;
			}
			Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
			AxolotlChestBlock target = BLOCKS.get(variant);
			if (state.is(target) || isOpen(level, pos, state)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				convert(level, pos, state, target);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** Someone looking inside: leave the chest alone, so nobody's open menu changes under them. */
	private static boolean isOpen(Level level, BlockPos pos, BlockState state) {
		if (level.getBlockEntity(pos) instanceof AxolotlChestBlockEntity axolotlChest) {
			return axolotlChest.openerCount() > 0;
		}
		if (ChestBlockEntity.getOpenCount(level, pos) > 0) {
			return true;
		}
		return state.getValue(ChestBlock.TYPE) != ChestType.SINGLE && ChestBlockEntity.getOpenCount(level, pos.relative(ChestBlock.getConnectedDirection(state))) > 0;
	}

	private static void convert(Level level, BlockPos pos, BlockState state, AxolotlChestBlock target) {
		if (!(level.getBlockEntity(pos) instanceof BaseContainerBlockEntity old)) {
			return;
		}
		// Take the contents out first, so replacing the block doesn't spill them.
		NonNullList<ItemStack> contents = NonNullList.withSize(old.getContainerSize(), ItemStack.EMPTY);
		for (int slot = 0; slot < contents.size(); slot++) {
			contents.set(slot, old.removeItemNoUpdate(slot));
		}
		var facing = state.getValue(state.hasProperty(ChestBlock.FACING) ? ChestBlock.FACING : AxolotlChestBlock.FACING);
		if (state.hasProperty(ChestBlock.TYPE) && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
			// The other half becomes a single chest and keeps its own contents.
			BlockPos otherPos = pos.relative(ChestBlock.getConnectedDirection(state));
			BlockState other = level.getBlockState(otherPos);
			if (other.is(Blocks.CHEST)) {
				level.setBlock(otherPos, other.setValue(ChestBlock.TYPE, ChestType.SINGLE), Block.UPDATE_ALL);
			}
		}
		level.setBlock(pos, target.defaultBlockState().setValue(AxolotlChestBlock.FACING, facing), Block.UPDATE_ALL);
		if (level.getBlockEntity(pos) instanceof AxolotlChestBlockEntity chest) {
			for (int slot = 0; slot < contents.size() && slot < chest.getContainerSize(); slot++) {
				chest.setItem(slot, contents.get(slot));
			}
		}
	}
}
