package decorativeaxolotlblocks.block;

import java.util.Map;

import decorativeaxolotlblocks.StatueMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A large metal axolotl statue (gold, iron or copper) on a one block quartz pedestal.
 *
 * <p>It is made of 4 parts (like a bed is made of 2): the pedestal, and above it three invisible
 * parts for the axolotl's head, body and tail, which overhang the pedestal in front and behind.
 * The axolotl parts only collide where the axolotl is, like stairs or a bed. The pedestal is the
 * origin: it is where the player placed the statue, it holds the block entity, and the axolotl is
 * drawn from there.
 */
public class AxolotlStatueBlock extends Block implements EntityBlock {
	/** The direction the axolotl looks. */
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

	// Shapes for a statue looking north (towards z=0), in pixels. They follow the axolotl model at the
	// statue's scale, with the body centred on the pedestal: the head is 13.6 px wide and 8.5 px high,
	// the body 7 px high, the tail a thin fin. The tip of the tail reaches 5 px into the block behind
	// the tail part, without collision there.
	private static final Map<Direction, VoxelShape> HEAD_SHAPES = Shapes.rotateHorizontal(Shapes.or(
		Block.box(1.2, 0.0, 7.0, 14.8, 8.5, 15.5),
		Block.box(1.2, 0.0, 15.5, 14.8, 7.0, 16.0)));
	private static final Map<Direction, VoxelShape> BODY_SHAPES = Shapes.rotateHorizontal(
		Block.box(1.2, 0.0, 0.0, 14.8, 7.0, 16.0));
	private static final Map<Direction, VoxelShape> TAIL_SHAPES = Shapes.rotateHorizontal(Shapes.or(
		Block.box(1.2, 0.0, 0.0, 14.8, 7.0, 0.5),
		Block.box(7.0, 0.0, 0.5, 9.0, 8.5, 16.0)));

	public enum Part implements StringRepresentable {
		PEDESTAL("pedestal"),
		HEAD("head"),
		BODY("body"),
		TAIL("tail");

		private final String name;

		Part(final String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}

	private final StatueMaterial material;

	public AxolotlStatueBlock(final StatueMaterial material, final Properties properties) {
		super(properties);
		this.material = material;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH).setValue(PART, Part.PEDESTAL));
	}

	public StatueMaterial material() {
		return material;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PART);
	}

	/** Where a part is, given the pedestal's position. */
	public static BlockPos partPos(final BlockPos pedestal, final Direction facing, final Part part) {
		return switch (part) {
			case PEDESTAL -> pedestal;
			case HEAD -> pedestal.above().relative(facing);
			case BODY -> pedestal.above();
			case TAIL -> pedestal.above().relative(facing.getOpposite());
		};
	}

	public static BlockPos originPos(final BlockPos pos, final BlockState state) {
		Direction facing = state.getValue(FACING);
		return switch (state.getValue(PART)) {
			case PEDESTAL -> pos;
			case HEAD -> pos.relative(facing.getOpposite()).below();
			case BODY -> pos.below();
			case TAIL -> pos.relative(facing).below();
		};
	}

	public static boolean isOrigin(final BlockState state) {
		return state.getValue(PART) == Part.PEDESTAL;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		Direction facing = context.getHorizontalDirection().getOpposite();
		BlockPos origin = context.getClickedPos();
		Level level = context.getLevel();
		for (Part part : Part.values()) {
			BlockPos pos = partPos(origin, facing, part);
			if (!level.getWorldBorder().isWithinBounds(pos) || level.isOutsideBuildHeight(pos)
					|| !level.getBlockState(pos).canBeReplaced(context)) {
				return null;
			}
		}
		return this.defaultBlockState().setValue(FACING, facing);
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack itemStack) {
		if (level.isClientSide()) {
			return;
		}
		Direction facing = state.getValue(FACING);
		for (Part part : Part.values()) {
			if (part != Part.PEDESTAL) {
				level.setBlock(partPos(pos, facing, part), state.setValue(PART, part), Block.UPDATE_ALL);
			}
		}
		level.updateNeighborsAt(pos, Blocks.AIR);
		state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
	}

	/** If a part of the same statue next to this one is gone, this part goes too, so the whole statue disappears together. */
	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		Direction facing = state.getValue(FACING);
		BlockPos origin = originPos(pos, state);
		for (Part part : Part.values()) {
			if (partPos(origin, facing, part).equals(neighbourPos)) {
				boolean intact = neighbourState.is(this) && neighbourState.getValue(FACING) == facing && neighbourState.getValue(PART) == part;
				return intact ? state : Blocks.AIR.defaultBlockState();
			}
		}
		return state;
	}

	/** Breaking any part drops one statue (with the right tool, outside creative). The other parts vanish via {@link #updateShape}. */
	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (!level.isClientSide() && !player.preventsBlockDrops() && player.hasCorrectToolForDrops(state)) {
			popResource(level, originPos(pos, state), new ItemStack(this));
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		Direction facing = state.getValue(FACING);
		return switch (state.getValue(PART)) {
			case PEDESTAL -> Shapes.block();
			case HEAD -> HEAD_SHAPES.get(facing);
			case BODY -> BODY_SHAPES.get(facing);
			case TAIL -> TAIL_SHAPES.get(facing);
		};
	}

	/** The pedestal is a normal block model; the axolotl above it is drawn by the block entity renderer. */
	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return isOrigin(state) ? RenderShape.MODEL : RenderShape.INVISIBLE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return isOrigin(state) ? new AxolotlStatueBlockEntity(pos, state) : null;
	}
}
