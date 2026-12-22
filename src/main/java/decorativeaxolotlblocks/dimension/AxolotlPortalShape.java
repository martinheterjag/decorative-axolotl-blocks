package decorativeaxolotlblocks.dimension;

import java.util.Optional;

import org.apache.commons.lang3.mutable.MutableInt;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The inside of an axolotl portal frame: like vanilla's nether portal shape (2x3 to 21x21), but the
 * frame is axolotl head blocks (the {@link AxolotlDimension#PORTAL_FRAME} tag) and the inside fills
 * with axolotl portal blocks.
 */
public final class AxolotlPortalShape {
	private static final int MAX = 21;

	private final Direction.Axis axis;
	private final Direction rightDir;
	private final int numPortalBlocks;
	private final BlockPos bottomLeft;
	private final int height;
	private final int width;

	private AxolotlPortalShape(Direction.Axis axis, int numPortalBlocks, Direction rightDir, BlockPos bottomLeft, int width, int height) {
		this.axis = axis;
		this.numPortalBlocks = numPortalBlocks;
		this.rightDir = rightDir;
		this.bottomLeft = bottomLeft;
		this.width = width;
		this.height = height;
	}

	/** An empty, complete frame around {@code pos}, trying {@code preferredAxis} first. */
	public static Optional<AxolotlPortalShape> findEmpty(LevelAccessor level, BlockPos pos, Direction.Axis preferredAxis) {
		AxolotlPortalShape first = findAny(level, pos, preferredAxis);
		if (first.isValid() && first.numPortalBlocks == 0) {
			return Optional.of(first);
		}
		AxolotlPortalShape other = findAny(level, pos, preferredAxis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
		return other.isValid() && other.numPortalBlocks == 0 ? Optional.of(other) : Optional.empty();
	}

	public static AxolotlPortalShape findAny(BlockGetter level, BlockPos pos, Direction.Axis axis) {
		Direction rightDir = axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
		BlockPos bottomLeft = calculateBottomLeft(level, rightDir, pos);
		if (bottomLeft == null) {
			return new AxolotlPortalShape(axis, 0, rightDir, pos, 0, 0);
		}
		int width = calculateWidth(level, bottomLeft, rightDir);
		if (width == 0) {
			return new AxolotlPortalShape(axis, 0, rightDir, bottomLeft, 0, 0);
		}
		MutableInt portalBlocks = new MutableInt();
		int height = calculateHeight(level, bottomLeft, rightDir, width, portalBlocks);
		return new AxolotlPortalShape(axis, portalBlocks.intValue(), rightDir, bottomLeft, width, height);
	}

	private static boolean isFrame(BlockState state) {
		return state.is(AxolotlDimension.PORTAL_FRAME);
	}

	private static boolean isEmpty(BlockState state) {
		return state.isAir() || state.is(AxolotlDimension.PORTAL);
	}

	private static @Nullable BlockPos calculateBottomLeft(BlockGetter level, Direction rightDir, BlockPos pos) {
		int minY = Math.max(level.getMinY(), pos.getY() - MAX);
		while (pos.getY() > minY && isEmpty(level.getBlockState(pos.below()))) {
			pos = pos.below();
		}
		Direction leftDir = rightDir.getOpposite();
		int edge = distanceUntilEdgeAboveFrame(level, pos, leftDir) - 1;
		return edge < 0 ? null : pos.relative(leftDir, edge);
	}

	private static int calculateWidth(BlockGetter level, BlockPos bottomLeft, Direction rightDir) {
		int width = distanceUntilEdgeAboveFrame(level, bottomLeft, rightDir);
		return width >= 2 && width <= MAX ? width : 0;
	}

	private static int distanceUntilEdgeAboveFrame(BlockGetter level, BlockPos pos, Direction direction) {
		BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
		for (int width = 0; width <= MAX; width++) {
			blockPos.set(pos).move(direction, width);
			BlockState state = level.getBlockState(blockPos);
			if (!isEmpty(state)) {
				return isFrame(state) ? width : 0;
			}
			if (!isFrame(level.getBlockState(blockPos.move(Direction.DOWN)))) {
				break;
			}
		}
		return 0;
	}

	private static int calculateHeight(BlockGetter level, BlockPos bottomLeft, Direction rightDir, int width, MutableInt portalBlocks) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int height = distanceUntilTop(level, bottomLeft, rightDir, pos, width, portalBlocks);
		return height >= 3 && height <= MAX && hasTopFrame(level, bottomLeft, rightDir, pos, width, height) ? height : 0;
	}

	private static boolean hasTopFrame(BlockGetter level, BlockPos bottomLeft, Direction rightDir, BlockPos.MutableBlockPos pos, int width, int height) {
		for (int i = 0; i < width; i++) {
			if (!isFrame(level.getBlockState(pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, i)))) {
				return false;
			}
		}
		return true;
	}

	private static int distanceUntilTop(BlockGetter level, BlockPos bottomLeft, Direction rightDir, BlockPos.MutableBlockPos pos, int width,
			MutableInt portalBlocks) {
		for (int height = 0; height < MAX; height++) {
			if (!isFrame(level.getBlockState(pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, -1)))
					|| !isFrame(level.getBlockState(pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, width)))) {
				return height;
			}
			for (int i = 0; i < width; i++) {
				BlockState state = level.getBlockState(pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, i));
				if (!isEmpty(state)) {
					return height;
				}
				if (state.is(AxolotlDimension.PORTAL)) {
					portalBlocks.increment();
				}
			}
		}
		return MAX;
	}

	public boolean isValid() {
		return width >= 2 && width <= MAX && height >= 3 && height <= MAX;
	}

	public boolean isComplete() {
		return isValid() && numPortalBlocks == width * height;
	}

	public void createPortalBlocks(LevelAccessor level) {
		BlockState portal = AxolotlDimension.PORTAL.defaultBlockState().setValue(AxolotlPortalBlock.AXIS, axis);
		BlockPos.betweenClosed(bottomLeft, bottomLeft.relative(Direction.UP, height - 1).relative(rightDir, width - 1))
			.forEach(pos -> level.setBlock(pos, portal, 18));
	}
}
