package decorativeaxolotlblocks.pots;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.beds.AxolotlBeds;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;

/**
 * Potted axolotls. Using a bucket of axolotl on an empty flower pot puts the axolotl in it, an adult
 * or a baby like the one in the bucket, sitting up and looking at the player.
 */
public final class AxolotlPots {
	public static final List<PottedAxolotlBlock> BLOCKS = new ArrayList<>();
	public static BlockEntityType<PottedAxolotlBlockEntity> BLOCK_ENTITY;

	private AxolotlPots() {
	}

	public static String name(Axolotl.Variant variant, boolean baby) {
		return "potted_" + variant.getSerializedName() + (baby ? "_baby" : "") + "_axolotl";
	}

	public static PottedAxolotlBlock get(Axolotl.Variant variant, boolean baby) {
		for (PottedAxolotlBlock block : BLOCKS) {
			if (block.getVariant() == variant && block.isBaby() == baby) {
				return block;
			}
		}
		throw new IllegalArgumentException(name(variant, baby));
	}

	public static void register() {
		for (boolean baby : new boolean[] {false, true}) {
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name(variant, baby)));
				// Like a flower pot: breaks at once and pops off when pushed.
				PottedAxolotlBlock block = Registry.register(BuiltInRegistries.BLOCK, key, new PottedAxolotlBlock(variant, baby,
					BlockBehaviour.Properties.of().setId(key).instabreak().noOcclusion().pushReaction(PushReaction.POPPED)));
				ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
				Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
				BLOCKS.add(block);
			}
		}
		BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DecorativeAxolotlBlocks.id("potted_axolotl"),
			new BlockEntityType<>(PottedAxolotlBlockEntity::new, Set.copyOf(BLOCKS)));

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			if (!level.getBlockState(pos).is(Blocks.FLOWER_POT)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
				PottedAxolotlBlock target = get(variant, AxolotlBeds.isBaby(stack));
				level.setBlock(pos, target.defaultBlockState().setValue(PottedAxolotlBlock.FACING, player.getDirection().getOpposite()), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}
}
