package decorativeaxolotlblocks.client.pot;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import decorativeaxolotlblocks.client.StuffedAxolotlModels;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import org.joml.Vector3fc;

/** Item model part ({@code "type": "decorative_axolotl_blocks:potted_axolotl"}): the axolotl in the pot; the pot is a block model. */
public class PottedAxolotlSpecialRenderer implements NoDataSpecialModelRenderer {
	private final EntityModel<AxolotlRenderState> model;
	private final Axolotl.Variant variant;
	private final boolean baby;

	public PottedAxolotlSpecialRenderer(final EntityModel<AxolotlRenderState> model, final Axolotl.Variant variant, final boolean baby) {
		this.model = model;
		this.variant = variant;
		this.baby = baby;
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final int overlayCoords,
			final boolean hasFoil, final int outlineColor) {
		poseStack.pushPose();
		PottedAxolotlModels.applyTransform(poseStack, Direction.SOUTH, baby);
		PottedAxolotlModels.submit(collector, poseStack, model, variant, baby, lightCoords, outlineColor);
		poseStack.popPose();
	}

	@Override
	public void getExtents(final Consumer<Vector3fc> output) {
		PoseStack poseStack = new PoseStack();
		PottedAxolotlModels.applyTransform(poseStack, Direction.SOUTH, baby);
		model.setupAnim(StuffedAxolotlModels.pose(variant, baby));
		model.root().getExtentsForGui(poseStack, output);
	}

	public record Unbaked(Axolotl.Variant variant, boolean baby) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				Axolotl.Variant.CODEC.fieldOf("variant").forGetter(Unbaked::variant),
				Codec.BOOL.optionalFieldOf("baby", false).forGetter(Unbaked::baby)
			).apply(i, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public PottedAxolotlSpecialRenderer bake(final SpecialModelRenderer.BakingContext context) {
			return new PottedAxolotlSpecialRenderer(PottedAxolotlModels.bake(context.entityModelSet(), baby), variant, baby);
		}
	}
}
