package decorativeaxolotlblocks.cacti;

import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/**
 * A cactus that is part axolotl: it hurts, grows, flowers and breaks like a cactus, but its top block
 * has eyes and gills and its bottom block stands on four little legs. Its face looks towards
 * {@link #FACING}, the same way down the whole column.
 */
public class AxocactusBlock extends CactusBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	/** No axocactus above: this block has the face and gills. */
	public static final BooleanProperty TOP = BooleanProperty.create("top");
	/** No axocactus below: this block has the legs. */
	public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");

	public AxocactusBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.SOUTH).setValue(TOP, true).setValue(BOTTOM, true));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, TOP, BOTTOM);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		BlockState below = context.getLevel().getBlockState(pos.below());
		// Placed on top of another axocactus it looks the same way; otherwise at whoever placed it.
		Direction facing = below.is(this) ? below.getValue(FACING) : context.getHorizontalDirection().getOpposite();
		return withNeighbours(this.defaultBlockState().setValue(FACING, facing), context.getLevel(), pos);
	}

	/** Sets {@link #TOP} and {@link #BOTTOM} from the blocks above and below. */
	public BlockState withNeighbours(final BlockState state, final LevelReader level, final BlockPos pos) {
		return state.setValue(TOP, !level.getBlockState(pos.above()).is(this)).setValue(BOTTOM, !level.getBlockState(pos.below()).is(this));
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		BlockState updated = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		if (directionToNeighbour == Direction.UP) {
			return updated.setValue(TOP, !neighbourState.is(this));
		}
		if (directionToNeighbour == Direction.DOWN) {
			return updated.setValue(BOTTOM, !neighbourState.is(this));
		}
		return updated;
	}

	/** Vanilla cactus growth, but the new block looks the same way and the old top loses its face. */
	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		BlockPos above = pos.above();
		if (!level.isEmptyBlock(above)) {
			return;
		}
		int height = 1;
		int age = state.getValue(AGE);
		while (level.getBlockState(pos.below(height)).is(this)) {
			if (++height == 3 && age == 15) {
				return;
			}
		}
		if (age == 8 && this.canSurvive(this.defaultBlockState(), level, above)) {
			if (random.nextDouble() <= (height >= 3 ? 0.25 : 0.1)) {
				level.setBlockAndUpdate(above, Blocks.CACTUS_FLOWER.defaultBlockState());
			}
		} else if (age == 15 && height < 3) {
			level.setBlockAndUpdate(above, this.defaultBlockState().setValue(FACING, state.getValue(FACING)).setValue(TOP, true).setValue(BOTTOM, false));
			BlockState grown = state.setValue(AGE, 0).setValue(TOP, false);
			level.setBlock(pos, grown, Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS | Block.UPDATE_INVISIBLE);
			level.neighborChanged(grown, above, this, null, false);
		}
		if (age < 15) {
			level.setBlock(pos, level.getBlockState(pos).setValue(AGE, age + 1), Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS | Block.UPDATE_INVISIBLE);
		}
	}

	/**
	 * Like a cactus: on sand or another axocactus, nothing solid or lava beside it and no liquid above.
	 * It also grows on golden axolotl head blocks, the sand of the Axolotl Desert.
	 */
	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos side = pos.relative(direction);
			if (level.getBlockState(side).isSolid() || level.getFluidState(side).is(FluidTags.LAVA)) {
				return false;
			}
		}
		BlockState below = level.getBlockState(pos.below());
		return (below.is(this) || below.is(BlockTags.SUPPORTS_CACTUS) || below.is(AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.GOLD)))
			&& !level.getBlockState(pos.above()).liquid();
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}
}
