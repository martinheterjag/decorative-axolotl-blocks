package decorativeaxolotlblocks.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

public class AxolotlGlassRenderState extends BlockEntityRenderState {
	public Axolotl.Variant variant = Axolotl.Variant.DEFAULT;
	public boolean baby;
	public Direction facing = Direction.SOUTH;
}
