package decorativeaxolotlblocks.client.clothing;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Model layers for the axolotl hood and for posing the slippers. */
public final class ClothingModels {
	private ClothingModels() {
	}

	/**
	 * The parts of a humanoid model, without cubes, at the vanilla pivots, so that the humanoid
	 * animation moves them like the wearer's body.
	 */
	public static MeshDefinition emptyHumanoid() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
		return mesh;
	}

	public static final ModelLayerLocation TAIL_LAYER = new ModelLayerLocation(DecorativeAxolotlBlocks.id("axolotl_pants_tail"), "main");

	/**
	 * The axolotl's tail, at its own size, fixed to the body at the back of the waist and pointing
	 * back and a little up. Uses the copy of the axolotl texture in {@link ClothingTextures#hood}.
	 */
	public static LayerDefinition tail() {
		MeshDefinition mesh = emptyHumanoid();
		mesh.getRoot().getChild("body").addOrReplaceChild("tail",
			CubeListBuilder.create().texOffs(ClothingTextures.HOOD_AXOLOTL_U + 2, 19).addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 12.0F),
			PartPose.offsetAndRotation(0.0F, 10.5F, 2.0F, 0.15F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition legs() {
		return LayerDefinition.create(emptyHumanoid(), 64, 32);
	}

	/**
	 * An axolotl head worn as a hood: a shell one pixel around the wearer's head (head cube: x -4..4,
	 * y -8..0, z -4..4), open at the face below the forehead, with the axolotl's gills and eyes. The
	 * shell uses the skin part of {@link ClothingTextures#hood}, the gills its copy of the axolotl texture.
	 */
	public static LayerDefinition hood() {
		MeshDefinition mesh = emptyHumanoid();
		PartDefinition head = mesh.getRoot().getChild("head");
		int u = ClothingTextures.HOOD_AXOLOTL_U;
		head.addOrReplaceChild("hood", CubeListBuilder.create()
			.texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 1.0F, 10.0F)
			.texOffs(0, 12).addBox(-5.0F, -8.0F, 4.0F, 10.0F, 8.0F, 1.0F)
			.texOffs(24, 12).addBox(-5.0F, -8.0F, -5.0F, 1.0F, 8.0F, 9.0F)
			.texOffs(24, 30).addBox(4.0F, -8.0F, -5.0F, 1.0F, 8.0F, 9.0F)
			.texOffs(0, 22).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 2.0F, 1.0F)
			.texOffs(ClothingTextures.HOOD_EYE_U, ClothingTextures.HOOD_EYE_V).addBox(-5.6F, -7.6F, -5.6F, 1.0F, 1.0F, 1.0F)
			.texOffs(ClothingTextures.HOOD_EYE_U, ClothingTextures.HOOD_EYE_V).addBox(4.6F, -7.6F, -5.6F, 1.0F, 1.0F, 1.0F),
			PartPose.ZERO);
		// The axolotl's gills, at their own size: an axolotl's head is as wide as a player's.
		head.addOrReplaceChild("top_gills",
			CubeListBuilder.create().texOffs(u + 3, 37).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 0.0F), PartPose.offset(0.0F, -9.0F, 0.5F));
		head.addOrReplaceChild("left_gills",
			CubeListBuilder.create().texOffs(u, 40).addBox(-3.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F), PartPose.offset(-5.0F, -4.0F, 0.5F));
		head.addOrReplaceChild("right_gills",
			CubeListBuilder.create().texOffs(u + 11, 40).addBox(0.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F), PartPose.offset(5.0F, -4.0F, 0.5F));
		return LayerDefinition.create(mesh, 128, 64);
	}
}
