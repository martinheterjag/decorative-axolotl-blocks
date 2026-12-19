package decorativeaxolotlblocks.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;

import decorativeaxolotlblocks.StatueMaterial;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.joml.Vector3fc;

/** Item model part ({@code "type": "decorative_axolotl_blocks:axolotl_statue", "material": "gold"}): a small metal axolotl. */
public class AxolotlStatueSpecialRenderer implements NoDataSpecialModelRenderer {
	/** Fits the 27 pixel long model inside one block. */
	private static final float ITEM_SCALE = 0.55F;

	private final EntityModel<AxolotlRenderState> model;
	private final Model.Simple eyes = AxolotlStatueModels.bakeEyes();

	private final Identifier texture;
	private final Identifier eyeTexture;

	public AxolotlStatueSpecialRenderer(final EntityModel<AxolotlRenderState> model, final StatueMaterial material) {
		this.model = model;
		this.texture = AxolotlStatueTexture.id(material.metalBlock());
		this.eyeTexture = AxolotlStatueTexture.id(material.eyeBlock());
	}

	private static void transform(PoseStack poseStack) {
		poseStack.translate(0.5F, 0.0F, 0.5F);
		AxolotlStatueModels.applyModelTransform(poseStack, Direction.SOUTH, ITEM_SCALE, AxolotlStatueModels.Z_CENTER);
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final int overlayCoords,
			final boolean hasFoil, final int outlineColor) {
		poseStack.pushPose();
		transform(poseStack);
		collector.submitModel(model, AxolotlStatueModels.pose(), poseStack, AxolotlStatueModels.RENDER_TYPE.apply(texture), lightCoords, overlayCoords, outlineColor);
		collector.submitModel(eyes, Unit.INSTANCE, poseStack, eyeTexture, lightCoords, overlayCoords, outlineColor);
		poseStack.popPose();
	}

	@Override
	public void getExtents(final Consumer<Vector3fc> output) {
		PoseStack poseStack = new PoseStack();
		transform(poseStack);
		model.setupAnim(AxolotlStatueModels.pose());
		model.root().getExtentsForGui(poseStack, output);
	}

	public record Unbaked(StatueMaterial material) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = StatueMaterial.CODEC.fieldOf("material").xmap(Unbaked::new, Unbaked::material);

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public AxolotlStatueSpecialRenderer bake(final SpecialModelRenderer.BakingContext context) {
			return new AxolotlStatueSpecialRenderer(AxolotlStatueModels.bake(context.entityModelSet()), material);
		}
	}
}
