package decorativeaxolotlblocks.client.cushion;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.CushionRenderState;

/**
 * A soft, flat axolotl to sit on: a body a quarter block high with a head in front, gills standing
 * up, legs lying flat beside it and the tail out behind. Model units, with the ground at y = 24 and
 * the face towards -z. The texture layout is painted by {@link AxolotlCushionTexture}.
 */
public class AxolotlCushionModel extends EntityModel<CushionRenderState> {
	public AxolotlCushionModel(final ModelPart root) {
		super(root);
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("cushion", CubeListBuilder.create()
			.texOffs(0, 0).addBox(-7.0F, 20.0F, -5.0F, 14.0F, 4.0F, 12.0F)                 // body
			.texOffs(0, 16).addBox(-6.0F, 20.0F, -9.0F, 12.0F, 4.0F, 4.0F)                 // head
			.texOffs(0, 24).addBox(-6.0F, 15.0F, -6.0F, 12.0F, 5.0F, 0.0F)                 // top gills
			.texOffs(24, 24).addBox(6.0F, 15.0F, -7.0F, 3.0F, 7.0F, 0.0F)                  // side gills
			.texOffs(30, 24).addBox(-9.0F, 15.0F, -7.0F, 3.0F, 7.0F, 0.0F)
			.texOffs(36, 24).addBox(7.0F, 23.9F, -4.0F, 4.0F, 0.0F, 3.0F)                  // legs
			.texOffs(36, 24).addBox(-11.0F, 23.9F, -4.0F, 4.0F, 0.0F, 3.0F)
			.texOffs(36, 24).addBox(7.0F, 23.9F, 3.0F, 4.0F, 0.0F, 3.0F)
			.texOffs(36, 24).addBox(-11.0F, 23.9F, 3.0F, 4.0F, 0.0F, 3.0F)
			.texOffs(0, 32).addBox(0.0F, 20.0F, 7.0F, 0.0F, 4.0F, 8.0F),                   // tail
			PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}
}
