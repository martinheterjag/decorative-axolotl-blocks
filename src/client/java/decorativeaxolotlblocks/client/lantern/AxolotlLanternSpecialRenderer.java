package decorativeaxolotlblocks.client.lantern;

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

/** Item model part ({@code "type": "decorative_axolotl_blocks:axolotl_lantern"}): the sitting, glowing axolotl. */
public class AxolotlLanternSpecialRenderer implements NoDataSpecialModelRenderer {
	private final EntityModel<AxolotlRenderState> model;
	private final Axolotl.Variant variant;
	private final boolean baby;
	private final boolean soul;

	public AxolotlLanternSpecialRenderer(final EntityModel<AxolotlRenderState> model, final Axolotl.Variant variant, final boolean baby, final boolean soul) {
		this.model = model;
		this.variant = variant;
		this.baby = baby;
		this.soul = soul;
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final int overlayCoords,
			final boolean hasFoil, final int outlineColor) {
		poseStack.pushPose();
		AxolotlLanternModels.applyTransform(poseStack, Direction.SOUTH, baby, false);
		AxolotlLanternModels.submit(collector, poseStack, model, variant, baby, soul, lightCoords, outlineColor);
		poseStack.popPose();
	}

	@Override
	public void getExtents(final Consumer<Vector3fc> output) {
		PoseStack poseStack = new PoseStack();
		AxolotlLanternModels.applyTransform(poseStack, Direction.SOUTH, baby, false);
		model.setupAnim(StuffedAxolotlModels.pose(variant, baby));
		model.root().getExtentsForGui(poseStack, output);
	}

	public record Unbaked(Axolotl.Variant variant, boolean baby, boolean soul) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				Axolotl.Variant.CODEC.fieldOf("variant").forGetter(Unbaked::variant),
				Codec.BOOL.optionalFieldOf("baby", false).forGetter(Unbaked::baby),
				Codec.BOOL.optionalFieldOf("soul", false).forGetter(Unbaked::soul)
			).apply(i, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public AxolotlLanternSpecialRenderer bake(final SpecialModelRenderer.BakingContext context) {
			return new AxolotlLanternSpecialRenderer(AxolotlLanternModels.bake(context.entityModelSet(), baby, false), variant, baby, soul);
		}
	}
}
