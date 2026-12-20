package decorativeaxolotlblocks.client.clothing;

import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.client.StuffedAxolotlModels;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;

/**
 * Draws axolotl slippers: a small axolotl around each foot, looking forward, using the vanilla
 * axolotl model and texture.
 */
public class SlipperRenderer implements ArmorRenderer {
	/** Makes the axolotl's body 5.6 px wide and 3.2 px high, around the 4x4 px foot. */
	private static final float SCALE = 0.7F;
	/** Model y of the bottom of the axolotl's body, which rests on the sole. */
	private static final float BELLY_Y = 21.5F;
	/** Model z of the middle of the axolotl's body, which goes under the middle of the foot. */
	private static final float BODY_Z_CENTER = 1.0F;
	/** The tail curls up behind the heel, like the back of a slipper, instead of trailing on the ground. */
	public static final float TAIL_LIFT = 1.1F;
	/** Leg length: the sole is this far below the leg's pivot. */
	private static final float LEG_LENGTH = 12.0F;

	private final HumanoidModel<HumanoidRenderState> legs;
	private final EntityModel<AxolotlRenderState> axolotl;
	private final AxolotlRenderState pose;
	private final Identifier texture;

	public SlipperRenderer(final HumanoidModel<HumanoidRenderState> legs, final EntityModel<AxolotlRenderState> axolotl, final Axolotl.Variant variant) {
		this.legs = legs;
		this.axolotl = axolotl;
		this.pose = StuffedAxolotlModels.pose(variant, false);
		this.texture = StuffedAxolotlModels.texture(variant, false);
	}

	@Override
	public void render(final PoseStack poseStack, final SubmitNodeCollector collector, final ItemStack stack, final HumanoidRenderState state,
			final EquipmentSlot slot, final int light, final HumanoidModel<HumanoidRenderState> contextModel) {
		// Pose an empty humanoid model like the wearer to find where the feet are.
		legs.setupAnim(state);
		submitSlipper(legs.rightLeg, poseStack, collector, light, state.outlineColor);
		submitSlipper(legs.leftLeg, poseStack, collector, light, state.outlineColor);
	}

	private void submitSlipper(ModelPart leg, PoseStack poseStack, SubmitNodeCollector collector, int light, int outline) {
		poseStack.pushPose();
		legs.root().translateAndRotate(poseStack);
		leg.translateAndRotate(poseStack);
		poseStack.translate(0.0F, LEG_LENGTH / 16.0F, 0.0F);
		poseStack.scale(SCALE, SCALE, SCALE);
		poseStack.translate(0.0F, -BELLY_Y / 16.0F, -BODY_Z_CENTER / 16.0F);
		collector.submitModel(axolotl, pose, poseStack, texture, light, OverlayTexture.NO_OVERLAY, outline);
		poseStack.popPose();
	}
}
