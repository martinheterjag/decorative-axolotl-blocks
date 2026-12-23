package decorativeaxolotlblocks.client;

import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** Model and placement of the axolotl statues. */
public final class AxolotlStatueModels {
	/** The straight adult model is 27 pixels long (head z=-9 to tail z=18); this makes it about 2.9 blocks long. */
	public static final float STATUE_SCALE = 1.7F;
	/** Middle of the straight adult model along its length, in model pixels. */
	public static final float Z_CENTER = 4.5F;
	/** Middle of the body (z=-4 to 6), in model pixels. The statue is placed with its belly centred on the pedestal. */
	private static final float BODY_Z_CENTER = 1.0F;
	/**
	 * In the resting pose the body hangs 2.5 pixels above the feet on its sprawled legs.
	 * Lowering it by that much makes the belly rest on the pedestal.
	 */
	private static final float BELLY_DROP = 2.5F;

	private AxolotlStatueModels() {
	}

	public static EntityModel<AxolotlRenderState> bake(EntityModelSet models) {
		return new StuffedAdultAxolotlModel(FlatFaces.showFrontFromBehind(models.bakeLayer(ModelLayers.AXOLOTL)), 0.0F);
	}

	/**
	 * Two small cubes for eyes, on the front corners of the head, drawn with a contrasting block texture. They are in the axolotl model's root
	 * coordinates, which works because the statue's head is never rotated
	 * (head pivot at 0, 19.5, -4; head box x -4..4, y 16.5..21.5, z -9..-4).
	 */
	public static Model.Simple bakeEyes() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// 2x2x2 cubes centred on the front corners of the head (x=+-4, z=-9) at mid height (y=19),
		// where a live axolotl's eyes are. They wrap around the corner and show from the front and the side.
		CubeListBuilder eyes = CubeListBuilder.create()
			.texOffs(0, 0).addBox(-5.0F, 18.0F, -10.0F, 2.0F, 2.0F, 2.0F)
			.texOffs(16, 0).addBox(3.0F, 18.0F, -10.0F, 2.0F, 2.0F, 2.0F);
		root.addOrReplaceChild("eyes", eyes, PartPose.ZERO);
		return new Model.Simple(LayerDefinition.create(mesh, 64, 64).bakeRoot(), RENDER_TYPE);
	}

	public static AxolotlRenderState pose() {
		return StuffedAxolotlModels.pose(Axolotl.Variant.GOLD, false);
	}

	/**
	 * Render type with back faces culled. The axolotl's tail, fin, gills and legs are flat planes with a
	 * texture on each side; drawing both sides of a plane at the same spot makes them flicker (z-fighting),
	 * which is easy to see at statue size. With culling only the side that faces the camera is drawn.
	 */
	public static final Function<Identifier, RenderType> RENDER_TYPE = RenderTypes::entityCutoutCull;

	/** Height of the quartz pedestal the axolotl stands on, in blocks. */
	public static final float PEDESTAL_HEIGHT = 1.0F;

	/**
	 * From the pedestal block's corner to model space: centred on top of the pedestal and looking
	 * towards {@code facing}. The head and tail overhang the pedestal.
	 */
	public static void applyWorldTransform(PoseStack poseStack, Direction facing) {
		poseStack.translate(0.5F, PEDESTAL_HEIGHT, 0.5F);
		applyModelTransform(poseStack, facing, STATUE_SCALE, BODY_Z_CENTER);
	}

	/** Rotates, scales and flips so the model stands on y=0 with model z={@code zCenter} at the current origin. */
	public static void applyModelTransform(PoseStack poseStack, Direction facing, float scale, float zCenter) {
		poseStack.rotate(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
		poseStack.scale(scale, scale, scale);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		// Model y points down after the flip, so a positive offset lowers the model.
		poseStack.translate(0.0F, EntityModel.MODEL_Y_OFFSET + BELLY_DROP / 16.0F, -zCenter / 16.0F);
	}
}
