package decorativeaxolotlblocks.client.pot;

import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.pots.PottedAxolotlBlock;
import decorativeaxolotlblocks.pots.PottedAxolotlBlockEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the axolotl sitting in a potted axolotl's flower pot. */
public class PottedAxolotlRenderer implements BlockEntityRenderer<PottedAxolotlBlockEntity, PottedAxolotlRenderer.State> {
	private final EntityModel<AxolotlRenderState> adult;
	private final EntityModel<AxolotlRenderState> baby;

	public PottedAxolotlRenderer(final BlockEntityRendererProvider.Context context) {
		this.adult = PottedAxolotlModels.bake(context.entityModelSet(), false);
		this.baby = PottedAxolotlModels.bake(context.entityModelSet(), true);
	}

	public static class State extends BlockEntityRenderState {
		Axolotl.Variant variant = Axolotl.Variant.DEFAULT;
		boolean baby;
		Direction facing = Direction.SOUTH;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final PottedAxolotlBlockEntity blockEntity, final State state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = blockEntity.getBlockState();
		if (blockState.getBlock() instanceof PottedAxolotlBlock block) {
			state.variant = block.getVariant();
			state.baby = block.isBaby();
			state.facing = blockState.getValue(PottedAxolotlBlock.FACING);
		}
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		poseStack.pushPose();
		PottedAxolotlModels.applyTransform(poseStack, state.facing, state.baby);
		PottedAxolotlModels.submit(collector, poseStack, state.baby ? baby : adult, state.variant, state.baby, state.lightCoords, 0);
		poseStack.popPose();
	}
}
