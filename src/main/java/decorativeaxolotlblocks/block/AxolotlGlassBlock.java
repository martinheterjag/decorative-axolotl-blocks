package decorativeaxolotlblocks.block;

import decorativeaxolotlblocks.CaseGlass;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/**
 * A vanilla-looking glass block with a stuffed axolotl of a fixed variant and age inside.
 * The axolotl is drawn by a block entity renderer.
 */
public class AxolotlGlassBlock extends TransparentBlock implements EntityBlock {
	/** The direction the axolotl looks. */
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	private final CaseGlass glass;
	private final Axolotl.Variant variant;
	private final boolean baby;

	public AxolotlGlassBlock(final Properties properties, final CaseGlass glass, final Axolotl.Variant variant, final boolean baby) {
		super(properties);
		this.glass = glass;
		this.variant = variant;
		this.baby = baby;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH));
	}

	public CaseGlass getGlass() {
		return glass;
	}

	public Axolotl.Variant getVariant() {
		return variant;
	}

	public boolean isBaby() {
		return baby;
	}

	/** True if {@code state} is glass of the same colour, so the face between them is hidden like between two glass blocks. */
	public boolean isSameGlass(final BlockState state) {
		return state.is(glass.glassBlock()) || state.getBlock() instanceof AxolotlGlassBlock other && other.glass.equals(glass);
	}

	@Override
	protected boolean skipRendering(final BlockState state, final BlockState neighborState, final Direction direction) {
		return isSameGlass(neighborState) || super.skipRendering(state, neighborState, direction);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		// Face the player who places it.
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new AxolotlGlassBlockEntity(pos, state);
	}
}
