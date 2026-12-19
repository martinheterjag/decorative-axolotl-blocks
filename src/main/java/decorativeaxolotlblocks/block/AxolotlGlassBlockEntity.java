package decorativeaxolotlblocks.block;

import decorativeaxolotlblocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds no data: it only exists so the client can draw the axolotl with a block entity renderer. */
public class AxolotlGlassBlockEntity extends BlockEntity {
	public AxolotlGlassBlockEntity(final BlockPos pos, final BlockState state) {
		super(ModBlocks.AXOLOTL_GLASS_BLOCK_ENTITY, pos, state);
	}
}
