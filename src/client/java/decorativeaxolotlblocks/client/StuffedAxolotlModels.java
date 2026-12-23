package decorativeaxolotlblocks.client;

import java.util.Locale;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.axolotl.BabyAxolotlModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** Vanilla axolotl models, textures and the transform that places one inside a glass block. */
public final class StuffedAxolotlModels {
	/**
	 * Adult axolotls are about 1.7 blocks long, so they are shrunk to fit inside one block.
	 * With the tail curled (see {@link StuffedAdultAxolotlModel}) the model is about 23.8 pixels long.
	 */
	private static final float ADULT_SCALE = 0.65F;
	/** Babies keep more of their size so they stay easy to see. */
	private static final float BABY_SCALE = 0.75F;
	/** Middle of the adult model from head tip (z=-9) to curled tail tip (z=about 14.8), in model pixels. */
	private static final float ADULT_Z_CENTER = 2.9F;
	/** Lifts the axolotl just off the bottom face of the glass so they don't z-fight. */
	private static final float FLOOR_HEIGHT = 0.01F;

	private StuffedAxolotlModels() {
	}

	public static EntityModel<AxolotlRenderState> bake(EntityModelSet models, boolean baby) {
		return baby
			? new BabyAxolotlModel(FlatFaces.showFrontFromBehind(models.bakeLayer(ModelLayers.AXOLOTL_BABY)))
			: new StuffedAdultAxolotlModel(FlatFaces.showFrontFromBehind(models.bakeLayer(ModelLayers.AXOLOTL)));
	}

	/**
	 * Culls back faces: the legs are flat boxes with a picture on both sides in the same plane, and
	 * drawing both makes them flicker (z-fighting). Vanilla draws them without culling. The gills, tail
	 * and fin show from behind as well thanks to {@link FlatFaces}, applied in {@link #bake}.
	 */
	public static RenderType renderType(Axolotl.Variant variant, boolean baby) {
		return RenderTypes.entityCutoutCull(texture(variant, baby));
	}

	public static Identifier texture(Axolotl.Variant variant, boolean baby) {
		return Identifier.withDefaultNamespace(String.format(Locale.ROOT, "textures/entity/axolotl/axolotl_%s%s.png",
			variant.getSerializedName(), baby ? "_baby" : ""));
	}

	/** A still pose: resting on the ground, not swimming or playing dead. */
	public static AxolotlRenderState pose(Axolotl.Variant variant, boolean baby) {
		AxolotlRenderState state = new AxolotlRenderState();
		state.variant = variant;
		state.isBaby = baby;
		state.inWaterFactor = 0.0F;
		state.onGroundFactor = 1.0F;
		state.movingFactor = 0.0F;
		state.playingDeadFactor = 0.0F;
		state.ageInTicks = 0.0F;
		return state;
	}

	/**
	 * Moves the pose stack from block space (0..1, origin at the block corner) to entity model space,
	 * with the axolotl lying on the bottom of the block and looking towards {@code facing}.
	 */
	public static void applyTransform(PoseStack poseStack, Direction facing, boolean baby) {
		float scale = baby ? BABY_SCALE : ADULT_SCALE;
		poseStack.translate(0.5F, FLOOR_HEIGHT, 0.5F);
		poseStack.rotate(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
		poseStack.scale(scale, scale, scale);
		// Same flip and offset as LivingEntityRenderer, so the model's feet end up at y = 0.
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, EntityModel.MODEL_Y_OFFSET, baby ? 0.0F : -ADULT_Z_CENTER / 16.0F);
	}
}
