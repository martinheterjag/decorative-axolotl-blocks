package decorativeaxolotlblocks.lanterns;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A glowing axolotl sitting up like a lantern. It stands on a block or hangs on a chain, like a
 * lantern, and looks towards {@link #FACING}. The axolotl itself is drawn by a block entity
 * renderer; the block model only has the chain.
 */
public class AxolotlLanternBlock extends LanternBlock implements EntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape ADULT_STANDING = Block.column(8.0, 0.0, 10.0);
	private static final VoxelShape BABY_STANDING = Block.column(6.0, 0.0, 7.0);
	private static final VoxelShape CHAIN = Block.column(3.0, 10.0, 16.0);

	private final Axolotl.Variant variant;
	private final boolean baby;
	private final boolean soul;

	public AxolotlLanternBlock(final Axolotl.Variant variant, final boolean baby, final boolean soul, final BlockBehaviour.Properties properties) {
		super(properties);
		this.variant = variant;
		this.baby = baby;
		this.soul = soul;
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.SOUTH));
	}

	public Axolotl.Variant getVariant() {
		return variant;
	}

	public boolean isBaby() {
		return baby;
	}

	public boolean isSoul() {
		return soul;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		// Looks at whoever placed it.
		return state == null ? null : state.setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		VoxelShape body = baby ? BABY_STANDING : ADULT_STANDING;
		return state.getValue(HANGING) ? Shapes.or(body.move(0.0, 1.0 / 16.0, 0.0), CHAIN) : body;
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
		return new AxolotlLanternBlockEntity(pos, state);
	}
}
