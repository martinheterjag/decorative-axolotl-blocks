package decorativeaxolotlblocks.client.lantern;

import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.lanterns.AxolotlLanternBlock;
import decorativeaxolotlblocks.lanterns.AxolotlLanternBlockEntity;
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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the sitting, glowing axolotl of an axolotl lantern. */
public class AxolotlLanternRenderer implements BlockEntityRenderer<AxolotlLanternBlockEntity, AxolotlLanternRenderer.State> {
	/** Indexed by baby, then hanging. */
	private final EntityModel<AxolotlRenderState>[][] models;

	@SuppressWarnings("unchecked")
	public AxolotlLanternRenderer(final BlockEntityRendererProvider.Context context) {
		this.models = new EntityModel[2][2];
		for (int baby = 0; baby < 2; baby++) {
			for (int hanging = 0; hanging < 2; hanging++) {
				models[baby][hanging] = AxolotlLanternModels.bake(context.entityModelSet(), baby == 1, hanging == 1);
			}
		}
	}

	public static class State extends BlockEntityRenderState {
		Axolotl.Variant variant = Axolotl.Variant.DEFAULT;
		boolean baby;
		boolean soul;
		boolean hanging;
		Direction facing = Direction.SOUTH;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final AxolotlLanternBlockEntity blockEntity, final State state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = blockEntity.getBlockState();
		if (blockState.getBlock() instanceof AxolotlLanternBlock block) {
			state.variant = block.getVariant();
			state.baby = block.isBaby();
			state.soul = block.isSoul();
			state.hanging = blockState.getValue(LanternBlock.HANGING);
			state.facing = blockState.getValue(AxolotlLanternBlock.FACING);
		}
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		poseStack.pushPose();
		AxolotlLanternModels.applyTransform(poseStack, state.facing, state.baby, state.hanging);
		AxolotlLanternModels.submit(collector, poseStack, models[state.baby ? 1 : 0][state.hanging ? 1 : 0], state.variant, state.baby, state.soul,
			state.lightCoords, 0);
		poseStack.popPose();
	}
}
