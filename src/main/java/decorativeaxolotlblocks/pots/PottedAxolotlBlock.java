package decorativeaxolotlblocks.pots;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A flower pot with an axolotl sitting up in it, looking towards {@link #FACING}. The pot is a block
 * model; the axolotl is drawn by a block entity renderer. An empty bucket takes the axolotl out
 * again, leaving the empty flower pot.
 */
public class PottedAxolotlBlock extends Block implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	/** The pot, and the axolotl's head above it. */
	private static final VoxelShape ADULT_SHAPE = Block.column(6.0, 0.0, 12.0);
	private static final VoxelShape BABY_SHAPE = Block.column(6.0, 0.0, 9.0);

	private final Axolotl.Variant variant;
	private final boolean baby;

	public PottedAxolotlBlock(final Axolotl.Variant variant, final boolean baby, final BlockBehaviour.Properties properties) {
		super(properties);
		this.variant = variant;
		this.baby = baby;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH));
	}

	public Axolotl.Variant getVariant() {
		return variant;
	}

	public boolean isBaby() {
		return baby;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		// Looks at whoever placed it.
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return baby ? BABY_SHAPE : ADULT_SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (!stack.is(Items.BUCKET)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, Blocks.FLOWER_POT.defaultBlockState(), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.BUCKET_FILL_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, bucket()));
		}
		return InteractionResult.SUCCESS;
	}

	/** A bucket of this axolotl, a baby if it is one. */
	public ItemStack bucket() {
		ItemStack bucket = new ItemStack(Items.AXOLOTL_BUCKET);
		bucket.set(DataComponents.AXOLOTL_VARIANT, variant);
		if (baby) {
			CompoundTag tag = new CompoundTag();
			tag.putInt("Age", -24000);
			bucket.set(DataComponents.BUCKET_ENTITY_DATA, CustomData.of(tag));
		}
		return bucket;
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new PottedAxolotlBlockEntity(pos, state);
	}
}
