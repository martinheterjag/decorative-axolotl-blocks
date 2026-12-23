package decorativeaxolotlblocks.client.cushion;

import decorativeaxolotlblocks.client.FlatFaces;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import decorativeaxolotlblocks.cushions.AxolotlCushion;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.CushionRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** Draws an axolotl cushion, its face towards whoever placed it. */
public class AxolotlCushionRenderer extends EntityRenderer<AxolotlCushion, CushionRenderState> {
	private final AxolotlCushionModel model;

	public AxolotlCushionRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation layer, final Axolotl.Variant variant) {
		super(context);
		this.model = new AxolotlCushionModel(FlatFaces.showFrontFromBehind(context.bakeLayer(layer)));
	}

	@Override
	public void extractRenderState(final AxolotlCushion cushion, final CushionRenderState state, final float partialTicks) {
		super.extractRenderState(cushion, state, partialTicks);
		state.direction = Direction.fromYRot(cushion.getYRot());
		state.texture = AxolotlCushionTexture.id(cushion.variant());
	}

	@Override
	public void submit(final CushionRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		poseStack.pushPose();
		// The cushion faces the way the player looked when placing it; the axolotl looks back at them.
		poseStack.rotateDegrees(Axis.YP, -state.direction.toYRot());
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.5F, 0.0F);
		// Back faces are culled so the flat gills, legs and tail don't flicker; their texture has both sides.
		collector.submitModel(model, state, poseStack, RenderTypes.entityCutoutCull(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY,
			state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	@Override
	public CushionRenderState createRenderState() {
		return new CushionRenderState();
	}
}
