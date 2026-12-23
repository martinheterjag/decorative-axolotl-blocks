package decorativeaxolotlblocks.client.mob;

import java.util.List;
import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import decorativeaxolotlblocks.client.StuffedAxolotlModels;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/**
 * Draws a part of the vanilla axolotl (its head with the gills, or its tail fin) on another mob, as if
 * it were one of that mob's own parts: it follows the part of the mob's model it is fixed to as that
 * part turns and moves. The vanilla axolotl's flat gills and tail fin have their picture on one side and
 * are clear on the other, so they are drawn without culling (or they vanish when seen from the clear
 * side); nothing flickers, as only one of the two faces in the same plane has pixels.
 */
public class AxolotlPartLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
	/** The middle of the axolotl's head box, from the head's pivot (at the back of the head). */
	private static final float HEAD_MIDDLE_Y = -0.5F;
	private static final float HEAD_MIDDLE_Z = -2.5F;

	/**
	 * Where the axolotl part goes: fixed to the mob model's part at {@code path} (names from the
	 * root), with its middle (head) or root (tail) at x, y, z in that part's pixels, scaled and tilted
	 * forward by {@code xRot} degrees.
	 */
	public record Placement(List<String> path, float x, float y, float z, float scale, float xRot) {
		public static Placement of(float x, float y, float z, float scale, String... path) {
			return new Placement(List.of(path), x, y, z, scale, 0.0F);
		}

		public Placement tilted(float degrees) {
			return new Placement(path, x, y, z, scale, degrees);
		}
	}

	private final ModelPart part;
	/** The head's gills on their own, or null for the tail. */
	private final ModelPart gills;
	private final boolean head;
	private final Function<S, Axolotl.Variant> variant;
	private final Placement adult;
	private final Placement baby;

	public static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> AxolotlPartLayer<S, M> head(RenderLayerParent<S, M> parent,
			EntityModelSet models, Function<S, Axolotl.Variant> variant, Placement adult, Placement baby) {
		return new AxolotlPartLayer<>(parent, models, true, variant, adult, baby);
	}

	public static <S extends LivingEntityRenderState, M extends EntityModel<? super S>> AxolotlPartLayer<S, M> tail(RenderLayerParent<S, M> parent,
			EntityModelSet models, Function<S, Axolotl.Variant> variant, Placement adult, Placement baby) {
		return new AxolotlPartLayer<>(parent, models, false, variant, adult, baby);
	}

	private AxolotlPartLayer(final RenderLayerParent<S, M> parent, final EntityModelSet models, final boolean head,
			final Function<S, Axolotl.Variant> variant, final Placement adult, final Placement baby) {
		super(parent);
		this.part = bake(models, head ? "head" : "tail");
		if (head) {
			// The gills have their picture on one side only, the other side is clear, so they are drawn
			// without culling (or they would vanish from behind) and apart from the head, which is culled.
			this.gills = bake(models, "head");
			this.gills.skipDraw = true;
			for (ModelPart gill : this.part.getAllParts()) {
				if (gill != this.part) {
					gill.visible = false;
				}
			}
		} else {
			this.gills = null;
		}
		this.head = head;
		this.variant = variant;
		this.adult = adult;
		this.baby = baby;
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final S state, final float yRot,
			final float xRot) {
		if (state.isInvisible) {
			return;
		}
		Placement placement = state.isBaby ? baby : adult;
		poseStack.pushPose();
		ModelPart at = this.getParentModel().root();
		at.translateAndRotate(poseStack);
		for (String name : placement.path()) {
			at = at.getChild(name);
			at.translateAndRotate(poseStack);
		}
		float s = placement.scale();
		float x = placement.x();
		float y = placement.y() - (head ? s * HEAD_MIDDLE_Y : 0.0F);
		float z = placement.z() - (head ? s * HEAD_MIDDLE_Z : 0.0F);
		poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
		poseStack.rotateDegrees(Axis.XP, placement.xRot());
		poseStack.scale(s, s, s);
		Identifier texture = StuffedAxolotlModels.texture(variant.apply(state), false);
		int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
		// The head box is culled; the tail fin, like the gills, has its picture on one side only.
		collector.submitModelPart(part, poseStack, head ? RenderTypes.entityCutoutCull(texture) : RenderTypes.entityCutout(texture), lightCoords, overlay,
			null);
		if (gills != null) {
			collector.submitModelPart(gills, poseStack, RenderTypes.entityCutout(texture), lightCoords, overlay, null);
		}
		poseStack.popPose();
	}

	/** A part of the vanilla axolotl model, posed where the placement puts it rather than on the axolotl. */
	private static ModelPart bake(EntityModelSet models, String name) {
		ModelPart part = models.bakeLayer(ModelLayers.AXOLOTL).getChild("body").getChild(name);
		part.x = 0.0F;
		part.y = 0.0F;
		part.z = 0.0F;
		return part;
	}

	/**
	 * Hides the part of a model at the path (names from the root), with everything fixed to it, so an
	 * axolotl part can take its place. Its own boxes are skipped rather than the part made invisible,
	 * as some models make their head visible again every frame.
	 */
	public static <T extends EntityModel<?>> T hide(T model, String... path) {
		ModelPart part = model.root();
		for (String name : path) {
			if (!part.hasChild(name)) {
				return model;
			}
			part = part.getChild(name);
		}
		// Skipped rather than made invisible, all the way down: some models make parts visible again
		// every frame (the horse saddle's reins when ridden).
		for (ModelPart child : part.getAllParts()) {
			child.skipDraw = true;
		}
		return model;
	}
}
