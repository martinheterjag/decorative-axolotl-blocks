package decorativeaxolotlblocks.client.pot;

import decorativeaxolotlblocks.client.FlatFaces;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import decorativeaxolotlblocks.client.StuffedAxolotlModels;
import decorativeaxolotlblocks.client.lantern.SittingAxolotlModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** Shared drawing of the axolotl sitting in a flower pot, for the block and for its item. */
public final class PottedAxolotlModels {
	/** Small enough for its body to fit in the pot. */
	private static final float ADULT_SCALE = 0.42F;
	private static final float BABY_SCALE = 0.55F;
	/** The top of the soil in the vanilla flower pot model. */
	private static final float SOIL = 4.0F / 16.0F;

	private PottedAxolotlModels() {
	}

	public static EntityModel<AxolotlRenderState> bake(EntityModelSet models, boolean baby) {
		return new SittingAxolotlModel(FlatFaces.showFrontFromBehind(models.bakeLayer(baby ? ModelLayers.AXOLOTL_BABY : ModelLayers.AXOLOTL)), baby, SittingAxolotlModel.Pose.POTTED);
	}

	/** Places the model in the pot, sitting on the soil, looking towards {@code facing}. */
	public static void applyTransform(PoseStack poseStack, Direction facing, boolean baby) {
		float scale = baby ? BABY_SCALE : ADULT_SCALE;
		poseStack.translate(0.5F, SOIL, 0.5F);
		poseStack.rotate(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
		poseStack.scale(scale, scale, scale);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, EntityModel.MODEL_Y_OFFSET, 0.0F);
	}

	/** Back faces are culled: the tail and fins are flat boxes whose two sides would flicker (z-fighting). */
	public static void submit(SubmitNodeCollector collector, PoseStack poseStack, EntityModel<AxolotlRenderState> model, Axolotl.Variant variant,
			boolean baby, int light, int outlineColor) {
		collector.submitModel(model, StuffedAxolotlModels.pose(variant, baby), poseStack,
			RenderTypes.entityCutoutCull(StuffedAxolotlModels.texture(variant, baby)), light, OverlayTexture.NO_OVERLAY, outlineColor);
	}
}
