package decorativeaxolotlblocks.lanterns;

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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Axolotl lanterns. Using a bucket of axolotl on a lantern or a soul lantern turns it into a glowing
 * axolotl sitting up, an adult or a baby like the one in the bucket, giving the same light as the
 * lantern it was. A hanging lantern stays hanging on its chain.
 */
public final class AxolotlLanterns {
	public static final List<AxolotlLanternBlock> BLOCKS = new ArrayList<>();
	public static BlockEntityType<AxolotlLanternBlockEntity> BLOCK_ENTITY;

	private AxolotlLanterns() {
	}

	public static String name(Axolotl.Variant variant, boolean baby, boolean soul) {
		return variant.getSerializedName() + (baby ? "_baby" : "") + "_axolotl_" + (soul ? "soul_" : "") + "lantern";
	}

	public static AxolotlLanternBlock get(Axolotl.Variant variant, boolean baby, boolean soul) {
		for (AxolotlLanternBlock block : BLOCKS) {
			if (block.getVariant() == variant && block.isBaby() == baby && block.isSoul() == soul) {
				return block;
			}
		}
		throw new IllegalArgumentException(name(variant, baby, soul));
	}

	public static void register() {
		for (boolean soul : new boolean[] {false, true}) {
			for (boolean baby : new boolean[] {false, true}) {
				for (Axolotl.Variant variant : Axolotl.Variant.values()) {
					ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name(variant, baby, soul)));
					int light = soul ? 10 : 15;
					AxolotlLanternBlock block = Registry.register(BuiltInRegistries.BLOCK, key, new AxolotlLanternBlock(variant, baby, soul,
						BlockBehaviour.Properties.of()
							.setId(key)
							.mapColor(MapColor.METAL)
							.forceSolidOn()
							.strength(3.5F)
							.sound(SoundType.LANTERN)
							.lightLevel(state -> light)
							.noOcclusion()
							.pushReaction(PushReaction.POPPED)));
					ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
					Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
					BLOCKS.add(block);
				}
			}
		}
		BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, DecorativeAxolotlBlocks.id("axolotl_lantern"),
			new BlockEntityType<>(AxolotlLanternBlockEntity::new, Set.copyOf(BLOCKS)));

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			boolean soul;
			if (state.is(Blocks.LANTERN)) {
				soul = false;
			} else if (state.is(Blocks.SOUL_LANTERN)) {
				soul = true;
			} else if (state.getBlock() instanceof AxolotlLanternBlock lantern) {
				soul = lantern.isSoul();
			} else {
				return InteractionResult.PASS;
			}
			Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
			AxolotlLanternBlock target = get(variant, AxolotlBeds.isBaby(stack), soul);
			if (state.is(target)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				// Keeps hanging or standing, and in water if it was; looks at the player.
				BlockState converted = target.defaultBlockState()
					.setValue(LanternBlock.HANGING, state.getValue(LanternBlock.HANGING))
					.setValue(LanternBlock.WATERLOGGED, state.getValue(LanternBlock.WATERLOGGED))
					.setValue(AxolotlLanternBlock.FACING, player.getDirection().getOpposite());
				level.setBlock(pos, converted, Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

}
