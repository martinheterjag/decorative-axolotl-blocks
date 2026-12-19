package decorativeaxolotlblocks.client;

import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.block.AxolotlStatueBlock;
import decorativeaxolotlblocks.block.AxolotlStatueBlockEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Unit;
import org.jspecify.annotations.Nullable;

/** Draws the whole 3x2 statue from its origin block. */
public class AxolotlStatueRenderer implements BlockEntityRenderer<AxolotlStatueBlockEntity, AxolotlStatueRenderState> {
	private final EntityModel<AxolotlRenderState> model;
	private final Model.Simple eyes = AxolotlStatueModels.bakeEyes();

	public AxolotlStatueRenderer(final BlockEntityRendererProvider.Context context) {
		this.model = AxolotlStatueModels.bake(context.entityModelSet());
	}

	@Override
	public AxolotlStatueRenderState createRenderState() {
		return new AxolotlStatueRenderState();
	}

	@Override
	public void extractRenderState(final AxolotlStatueBlockEntity blockEntity, final AxolotlStatueRenderState state,
			final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.facing = blockEntity.getBlockState().getValue(AxolotlStatueBlock.FACING);
		if (blockEntity.getBlockState().getBlock() instanceof AxolotlStatueBlock statue) {
			state.material = statue.material();
		}
	}

	@Override
	public void submit(final AxolotlStatueRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector,
			final CameraRenderState camera) {
		poseStack.pushPose();
		AxolotlStatueModels.applyWorldTransform(poseStack, state.facing);
		collector.submitModel(model, AxolotlStatueModels.pose(), poseStack, AxolotlStatueModels.RENDER_TYPE.apply(AxolotlStatueTexture.id(state.material.metalBlock())), state.lightCoords,
			OverlayTexture.NO_OVERLAY, 0);
		collector.submitModel(eyes, Unit.INSTANCE, poseStack, AxolotlStatueTexture.id(state.material.eyeBlock()), state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	/** The statue is bigger than its origin block, so keep drawing it when only other parts are on screen. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}
}
