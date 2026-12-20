package decorativeaxolotlblocks.beds;

import java.util.EnumMap;
import java.util.Map;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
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
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Axolotl beds. Emptying a bucket of axolotl on any bed turns it into one: a grown-up axolotl gives a
 * blanket with one big axolotl, a baby a blanket with many small ones. The bucket is left empty.
 */
public final class AxolotlBeds {
	public static final Map<Axolotl.Variant, AxolotlBedBlock> ADULT = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, AxolotlBedBlock> BABY = new EnumMap<>(Axolotl.Variant.class);

	private AxolotlBeds() {
	}

	public static String name(Axolotl.Variant variant, boolean baby) {
		return variant.getSerializedName() + (baby ? "_baby" : "") + "_axolotl_bed";
	}

	public static AxolotlBedBlock bed(Axolotl.Variant variant, boolean baby) {
		return (baby ? BABY : ADULT).get(variant);
	}

	public static void register() {
		for (boolean baby : new boolean[] {false, true}) {
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeAxolotlBlocks.id(name(variant, baby)));
				// Like a vanilla bed.
				AxolotlBedBlock block = Registry.register(BuiltInRegistries.BLOCK, key, new AxolotlBedBlock(variant, baby, BlockBehaviour.Properties.of()
					.setId(key)
					.mapColor(state -> state.getValue(BedBlock.PART) == BedPart.FOOT ? AxolotlHeadBlocks.mapColor(variant) : MapColor.WOOL)
					.sound(SoundType.WOOD)
					.strength(0.2F)
					.bounceRestitution(0.75F)
					.fallDistanceReduction(0.5F)
					.noOcclusion()
					.ignitedByLava()
					.pushReaction(PushReaction.POPPED)));
				ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
				Registry.register(BuiltInRegistries.ITEM, itemKey,
					new BlockItem(block, new Item.Properties().setId(itemKey).stacksTo(1).useBlockDescriptionPrefix()));
				(baby ? BABY : ADULT).put(variant, block);
			}
		}
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof BedBlock) || state.getValue(BedBlock.OCCUPIED)) {
				return InteractionResult.PASS;
			}
			Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
			AxolotlBedBlock bed = bed(variant, isBaby(stack));
			if (state.is(bed)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				convert(level, pos, state, bed);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

	/** A bucketed axolotl is a baby if its saved age is negative, as for any ageable mob. */
	public static boolean isBaby(ItemStack bucket) {
		return bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag().getIntOr("Age", 0) < 0;
	}

	/** Swaps both halves of the bed, keeping which way it faces. */
	private static void convert(Level level, BlockPos pos, BlockState state, AxolotlBedBlock bed) {
		BlockPos otherPos = pos.relative(BedBlock.getConnectedDirection(state));
		BlockState other = level.getBlockState(otherPos);
		BlockState newState = bed.defaultBlockState().setValue(BedBlock.FACING, state.getValue(BedBlock.FACING))
			.setValue(BedBlock.PART, state.getValue(BedBlock.PART));
		// Replace without updating neighbours first, so that neither half breaks for lack of the other.
		level.setBlock(pos, newState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		if (other.getBlock() == state.getBlock()) {
			level.setBlock(otherPos, newState.setValue(BedBlock.PART, other.getValue(BedBlock.PART)), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
	}
}
