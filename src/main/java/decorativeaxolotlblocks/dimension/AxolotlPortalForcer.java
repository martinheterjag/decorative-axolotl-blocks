package decorativeaxolotlblocks.dimension;

import java.util.Comparator;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Where an axolotl portal leads: the same x and z in the other world (overworld or Axolotl
 * Dimension). An axolotl portal near there is used if there is one; otherwise a new one is built on
 * the ground, in a frame of pink axolotl head blocks.
 */
public final class AxolotlPortalForcer {
	private static final int SEARCH_RADIUS = 32;

	private AxolotlPortalForcer() {
	}

	public static @Nullable TeleportTransition destination(ServerLevel current, Entity entity, BlockPos entryPos) {
		ServerLevel target = current.getServer().getLevel(current.dimension() == AxolotlDimension.LEVEL ? Level.OVERWORLD : AxolotlDimension.LEVEL);
		if (target == null) {
			return null;
		}
		BlockPos approximate = target.getWorldBorder().clampToBounds(entity.getX(), entity.getY(), entity.getZ());
		BlockState entryState = current.getBlockState(entryPos);
		Direction.Axis entryAxis = entryState.getOptionalValue(AxolotlPortalBlock.AXIS).orElse(Direction.Axis.X);

		BlockUtil.FoundRectangle exit;
		TeleportTransition.PostTeleportTransition post;
		Optional<BlockPos> found = findPortal(target, approximate);
		if (found.isPresent()) {
			BlockPos pos = found.get();
			BlockState portal = target.getBlockState(pos);
			exit = BlockUtil.getLargestRectangleAround(pos, portal.getValue(AxolotlPortalBlock.AXIS), 21, Direction.Axis.Y, 21,
				p -> target.getBlockState(p) == portal);
			post = TeleportTransition.PLAY_PORTAL_SOUND.then(e -> e.placePortalTicket(pos));
		} else {
			if (entity.isSpectator()) {
				return null;
			}
			exit = createPortal(target, approximate, entryAxis);
			post = TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET);
		}

		// Come out at the same place in the exit portal as you went into the entry portal, like vanilla.
		Vec3 offset;
		if (entryState.hasProperty(AxolotlPortalBlock.AXIS)) {
			BlockUtil.FoundRectangle entryArea = BlockUtil.getLargestRectangleAround(entryPos, entryAxis, 21, Direction.Axis.Y, 21,
				p -> current.getBlockState(p) == entryState);
			offset = entity.getRelativePortalPosition(entryAxis, entryArea);
		} else {
			offset = new Vec3(0.5, 0.0, 0.0);
		}
		Direction.Axis exitAxis = target.getBlockState(exit.minCorner).getOptionalValue(AxolotlPortalBlock.AXIS).orElse(Direction.Axis.X);
		EntityDimensions dimensions = entity.getDimensions(entity.getPose());
		double right = dimensions.width() / 2.0 + (exit.axis1Size - dimensions.width()) * offset.x();
		double up = (exit.axis2Size - dimensions.height()) * offset.y();
		double forward = 0.5 + offset.z();
		boolean xAligned = exitAxis == Direction.Axis.X;
		Vec3 targetPos = new Vec3(exit.minCorner.getX() + (xAligned ? right : forward), exit.minCorner.getY() + up,
			exit.minCorner.getZ() + (xAligned ? forward : right));
		Vec3 free = PortalShape.findCollisionFreePosition(targetPos, target, entity, dimensions);
		return new TeleportTransition(target, free, Vec3.ZERO, entryAxis == exitAxis ? 0 : 90, 0.0F,
			Relative.union(Relative.DELTA, Relative.ROTATION), post);
	}

	private static Optional<BlockPos> findPortal(ServerLevel level, BlockPos around) {
		PoiManager poi = level.getPoiManager();
		poi.ensureLoadedAndValid(level, around, SEARCH_RADIUS);
		return poi.getInSquare(type -> type.is(AxolotlDimension.PORTAL_POI), around, SEARCH_RADIUS, PoiManager.Occupancy.ANY)
			.map(PoiRecord::getPos)
			.filter(level.getWorldBorder()::isWithinBounds)
			.filter(pos -> level.getBlockState(pos).is(AxolotlDimension.PORTAL))
			.min(Comparator.<BlockPos>comparingDouble(p -> p.distSqr(around)).thenComparingInt(Vec3i::getY));
	}

	/**
	 * Builds a 2x3 portal in a frame of pink head blocks on the ground at x and z, on a small platform
	 * so it also stands over water, with room to step out on both sides. Returns its inside.
	 */
	private static BlockUtil.FoundRectangle createPortal(ServerLevel level, BlockPos around, Direction.Axis axis) {
		int x = around.getX();
		int z = around.getZ();
		int y = groundY(level, x, z);
		Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction forward = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
		BlockState frame = AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.LUCY).defaultBlockState();
		BlockPos bottomLeft = new BlockPos(x, y, z);
		for (int r = -1; r <= 2; r++) {
			for (int f = -1; f <= 1; f++) {
				// Ground under the frame and in front of and behind it, where there is none.
				BlockPos floor = bottomLeft.relative(right, r).relative(forward, f).below();
				if (!level.getBlockState(floor).isSolid()) {
					level.setBlock(floor, frame, Block.UPDATE_ALL);
				}
				// The frame's sides and top, and room around it.
				for (int h = 0; h < 4; h++) {
					BlockPos pos = bottomLeft.relative(right, r).relative(forward, f).above(h);
					boolean isFrame = f == 0 && (r == -1 || r == 2 || h == 3);
					level.setBlock(pos, isFrame ? frame : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
		// The frame's bottom row.
		for (int r = -1; r <= 2; r++) {
			level.setBlock(bottomLeft.relative(right, r).below(), frame, Block.UPDATE_ALL);
		}
		BlockState portal = AxolotlDimension.PORTAL.defaultBlockState().setValue(AxolotlPortalBlock.AXIS, axis);
		for (int r = 0; r < 2; r++) {
			for (int h = 0; h < 3; h++) {
				level.setBlock(bottomLeft.relative(right, r).above(h), portal, Block.UPDATE_CLIENTS);
			}
		}
		// The rectangle's corner is its lowest x and z, which is the left end for both axes here.
		return new BlockUtil.FoundRectangle(bottomLeft, 2, 3);
	}

	/** The first free block above the ground, under any tree, or above the water. */
	private static int groundY(ServerLevel level, int x, int z) {
		// Generate the chunk first: the heightmap of a chunk that is not there yet is empty.
		level.getChunk(x >> 4, z >> 4);
		int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, top - 1, z);
		while (pos.getY() > level.getMinY() + 1) {
			BlockState state = level.getBlockState(pos);
			boolean tree = AxolotlDimension.isTreeBlock(state);
			if (!state.isAir() && !tree) {
				break;
			}
			pos.move(Direction.DOWN);
		}
		int y = pos.getY() + 1;
		if (y <= level.getMinY() + 1) {
			y = level.getSeaLevel() + 1;
		}
		return Math.min(y, level.getMaxY() - 5);
	}
}
