package decorativeaxolotlblocks.client;

import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.block.AxolotlGlassBlock;
import decorativeaxolotlblocks.block.AxolotlGlassBlockEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the stuffed axolotl inside a glass block. */
public class AxolotlGlassRenderer implements BlockEntityRenderer<AxolotlGlassBlockEntity, AxolotlGlassRenderState> {
	private final EntityModel<AxolotlRenderState> adultModel;
	private final EntityModel<AxolotlRenderState> babyModel;

	public AxolotlGlassRenderer(final BlockEntityRendererProvider.Context context) {
		this.adultModel = StuffedAxolotlModels.bake(context.entityModelSet(), false);
		this.babyModel = StuffedAxolotlModels.bake(context.entityModelSet(), true);
	}

	@Override
	public AxolotlGlassRenderState createRenderState() {
		return new AxolotlGlassRenderState();
	}

	@Override
	public void extractRenderState(final AxolotlGlassBlockEntity blockEntity, final AxolotlGlassRenderState state,
			final float partialTicks, final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = blockEntity.getBlockState();
		if (blockState.getBlock() instanceof AxolotlGlassBlock block) {
			state.variant = block.getVariant();
			state.baby = block.isBaby();
			state.facing = blockState.getValue(AxolotlGlassBlock.FACING);
		}
	}

	@Override
	public void submit(final AxolotlGlassRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector,
			final CameraRenderState camera) {
		poseStack.pushPose();
		StuffedAxolotlModels.applyTransform(poseStack, state.facing, state.baby);
		EntityModel<AxolotlRenderState> model = state.baby ? babyModel : adultModel;
		collector.submitModel(model, StuffedAxolotlModels.pose(state.variant, state.baby), poseStack,
			StuffedAxolotlModels.renderType(state.variant, state.baby), state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}
}
