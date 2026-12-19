package decorativeaxolotlblocks.client.vehicle;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * The boat model with axolotl parts. Like the vanilla boat model it animates the paddles, but it
 * culls back faces, so the flat gills, legs and tail don't flicker.
 */
public class AxolotlBoatModel extends EntityModel<BoatRenderState> {
	private final ModelPart leftPaddle;
	private final ModelPart rightPaddle;

	public AxolotlBoatModel(final ModelPart root) {
		super(root, RenderTypes::entityCutoutCull);
		this.leftPaddle = root.getChild("left_paddle");
		this.rightPaddle = root.getChild("right_paddle");
	}

	@Override
	public void setupAnim(final BoatRenderState state) {
		super.setupAnim(state);
		animatePaddle(state.rowingTimeLeft, false, leftPaddle);
		animatePaddle(state.rowingTimeRight, true, rightPaddle);
	}

	/** Same paddle movement as the vanilla boat. */
	private static void animatePaddle(final float time, final boolean right, final ModelPart paddle) {
		paddle.xRot = Mth.clampedLerp((Mth.sin(-time) + 1.0F) / 2.0F, (float) (-Math.PI / 3), (float) (-Math.PI / 12));
		paddle.yRot = Mth.clampedLerp((Mth.sin(-time + 1.0F) + 1.0F) / 2.0F, (float) (-Math.PI / 4), (float) (Math.PI / 4));
		if (right) {
			paddle.yRot = (float) Math.PI - paddle.yRot;
		}
	}
}
