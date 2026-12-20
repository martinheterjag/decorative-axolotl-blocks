package decorativeaxolotlblocks.client;

import net.minecraft.client.model.animal.axolotl.AdultAxolotlModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;

/**
 * The vanilla adult axolotl in a straight, still pose: the head is not tilted
 * (vanilla cocks it while resting on the ground) and the tail is curled to the side
 * so a larger axolotl fits inside one block.
 */
public class StuffedAdultAxolotlModel extends AdultAxolotlModel {
	/** Sideways tail curl, in radians. */
	public static final float TAIL_CURL = 0.75F;

	private final ModelPart head;
	private final ModelPart tail;
	private final float tailCurl;
	private final float tailLift;

	public StuffedAdultAxolotlModel(final ModelPart root) {
		this(root, TAIL_CURL);
	}

	/** @param tailCurl sideways tail rotation in radians; 0 for a straight tail */
	public StuffedAdultAxolotlModel(final ModelPart root, final float tailCurl) {
		this(root, tailCurl, 0.0F);
	}

	/**
	 * @param tailCurl sideways tail rotation in radians; 0 for a straight tail
	 * @param tailLift upward tail rotation in radians; 0 for a tail along the ground
	 */
	public StuffedAdultAxolotlModel(final ModelPart root, final float tailCurl, final float tailLift) {
		super(root);
		this.tailCurl = tailCurl;
		this.tailLift = tailLift;
		ModelPart body = root.getChild("body");
		this.head = body.getChild("head");
		this.tail = body.getChild("tail");
	}

	@Override
	public void setupAnim(final AxolotlRenderState state) {
		super.setupAnim(state);
		this.head.xRot = 0.0F;
		this.head.yRot = 0.0F;
		this.head.zRot = 0.0F;
		this.tail.yRot = tailCurl;
		this.tail.xRot = tailLift;
	}
}
