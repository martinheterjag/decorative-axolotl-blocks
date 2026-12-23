package decorativeaxolotlblocks.client.lantern;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;

/**
 * The vanilla axolotl model, adult or baby, bent at its joints so it sits up on its bottom: the body
 * upright, the head bent forward again to look ahead, the tail back along the ground, the hind legs
 * forward and the front legs out to the sides like arms. Hanging, it hangs straight with its head
 * still looking ahead, and its tail and hind legs hang down. In a flower pot it sits straight up with
 * its tail curled up behind its back, so it fits in the pot.
 */
public class SittingAxolotlModel extends EntityModel<AxolotlRenderState> {
	private static final float HALF_PI = (float) Math.PI / 2;
	private static final float POTTED_TAIL = 2.5F;

	/** How it sits: on the ground, hanging from a chain or in a flower pot. */
	public enum Pose {
		SITTING, HANGING, POTTED
	}

	private final boolean baby;
	private final boolean hanging;
	private final boolean potted;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart leftFrontLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightHindLeg;

	public SittingAxolotlModel(final ModelPart root, final boolean baby, final Pose pose) {
		super(root);
		this.baby = baby;
		this.hanging = pose == Pose.HANGING;
		this.potted = pose == Pose.POTTED;
		this.body = baby ? root.getChild("root").getChild("body") : root.getChild("body");
		this.head = body.getChild("head");
		this.tail = body.getChild("tail");
		this.leftFrontLeg = body.getChild("left_front_leg");
		this.rightFrontLeg = body.getChild("right_front_leg");
		this.leftHindLeg = body.getChild("left_hind_leg");
		this.rightHindLeg = body.getChild("right_hind_leg");
	}

	@Override
	public void setupAnim(final AxolotlRenderState state) {
		super.setupAnim(state);
		// Sitting, the body leans back a little; hanging or in a pot, it is straight.
		float upright = -HALF_PI + (hanging || potted ? 0.0F : 0.15F);
		body.xRot = upright;
		head.xRot = -upright;
		// Sitting: back along the ground, its tip lifted a little. Hanging: straight down, a little back.
		// Potted: curled up behind its back.
		tail.xRot = hanging ? 0.15F : potted ? POTTED_TAIL : -upright + 0.2F;
		if (baby) {
			// Sits on its bottom: the body's back end is 3.25 behind its pivot.
			body.y = -3.6F;
			body.z = 0.0F;
			// The front legs already stick out sideways; turn them down a little like arms.
			leftFrontLeg.zRot = 0.5F;
			rightFrontLeg.zRot = -0.5F;
			leftFrontLeg.xRot = -upright;
			rightFrontLeg.xRot = -upright;
			if (hanging) {
				// Hind legs dangling.
				leftHindLeg.zRot = 1.3F;
				rightHindLeg.zRot = -1.3F;
			}
		} else {
			body.y = 22.6F;
			body.z = 0.0F;
			// Arms out to the sides, a little down.
			leftFrontLeg.zRot = -1.2F;
			rightFrontLeg.zRot = 1.2F;
			if (hanging) {
				// Hind legs dangling, a little forward.
				leftHindLeg.xRot = 1.2F;
				rightHindLeg.xRot = 1.2F;
			} else {
				// Hind legs forward along the ground, a little apart.
				leftHindLeg.yRot = -0.3F;
				rightHindLeg.yRot = 0.3F;
			}
		}
	}
}
