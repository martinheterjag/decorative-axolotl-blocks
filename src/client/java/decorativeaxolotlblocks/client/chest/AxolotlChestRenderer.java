package decorativeaxolotlblocks.client.chest;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import decorativeaxolotlblocks.chests.AxolotlChestBlock;
import decorativeaxolotlblocks.chests.AxolotlChestBlockEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/** Draws the axolotl chest's upper jaw, opening like a chest lid. The rest of the chest is its block model. */
public class AxolotlChestRenderer implements BlockEntityRenderer<AxolotlChestBlockEntity, AxolotlChestRenderer.State> {
	public static class State extends BlockEntityRenderState {
		Direction facing = Direction.NORTH;
		float open;
		@Nullable Identifier texture;
	}

	private final AxolotlChestLidModel model;

	public AxolotlChestRenderer(final BlockEntityRendererProvider.Context context, final ModelLayerLocation layer) {
		this.model = new AxolotlChestLidModel(context.bakeLayer(layer));
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final AxolotlChestBlockEntity chest, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(chest, state, partialTicks, camera, breakProgress);
		state.facing = chest.getBlockState().getValue(AxolotlChestBlock.FACING);
		// Eased like vanilla chest lids: quick to open, slowing down at the end.
		float closed = 1.0F - chest.getOpenNess(partialTicks);
		state.open = 1.0F - closed * closed * closed;
		state.texture = chest.getBlockState().getBlock() instanceof AxolotlChestBlock block ? AxolotlChestTexture.id(block.variant()) : null;
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		if (state.texture == null) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.0F, 0.5F);
		// The model's face is north; turn it to the side the block's face is on.
		poseStack.rotateDegrees(Axis.YP, 180.0F - state.facing.toYRot());
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.5F, 0.0F);
		collector.submitModel(model, state.open, poseStack, model.renderType(state.texture), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, 0);
		poseStack.popPose();
	}
}
