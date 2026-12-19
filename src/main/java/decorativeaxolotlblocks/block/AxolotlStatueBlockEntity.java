package decorativeaxolotlblocks.block;

import decorativeaxolotlblocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds no data: it only exists so the client can draw the statue with a block entity renderer. */
public class AxolotlStatueBlockEntity extends BlockEntity {
	public AxolotlStatueBlockEntity(final BlockPos pos, final BlockState state) {
		super(ModBlocks.AXOLOTL_STATUE_BLOCK_ENTITY, pos, state);
	}
}
