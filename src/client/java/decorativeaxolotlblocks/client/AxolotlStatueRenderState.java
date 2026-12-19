package decorativeaxolotlblocks.client;

import decorativeaxolotlblocks.StatueMaterial;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

public class AxolotlStatueRenderState extends BlockEntityRenderState {
	public Direction facing = Direction.SOUTH;
	public StatueMaterial material = StatueMaterial.GOLD;
}
