package decorativeaxolotlblocks.client.vehicle;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * The minecart model with axolotl parts. It culls back faces, so the flat gills, legs and tail don't
 * flicker, and it turns the axolotl around when the minecart is drawn the other way round.
 */
public class AxolotlMinecartModel extends EntityModel<MinecartRenderState> {
	private final ModelPart axolotl;

	public AxolotlMinecartModel(final ModelPart root) {
		super(root, RenderTypes::entityCutoutCull);
		this.axolotl = root.getChild("axolotl");
	}

	@Override
	public void setupAnim(final MinecartRenderState state) {
		super.setupAnim(state);
		if (state instanceof AxolotlMinecartRenderState axolotlState && axolotlState.turnedAround) {
			axolotl.yRot += (float) Math.PI;
		}
	}
}
