package decorativeaxolotlblocks.client.chest;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * The upper jaw of the axolotl chest: the lid, with the eyes on its front and the gills on top and
 * at the sides; and the floor of the mouth. Entity model units (y down, the block's bottom at y = 24, the face towards -z),
 * hinged at the back of the lower jaw. The model state is how far it is open, 0 to 1.
 */
public class AxolotlChestLidModel extends Model<Float> {
	/** How far the mouth opens, in radians. */
	private static final float MAX_OPEN = 1.2F;
	private final ModelPart lid;

	public AxolotlChestLidModel(final ModelPart root) {
		super(root, RenderTypes::entityCutoutCull);
		this.lid = root.getChild("lid");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		mesh.getRoot().addOrReplaceChild("lid", CubeListBuilder.create()
			.texOffs(0, 0).addBox(-7.0F, -6.0F, -14.0F, 14.0F, 6.0F, 14.0F)       // upper jaw: block y 8..14
			.texOffs(0, 20).addBox(-6.0F, -11.0F, -2.5F, 12.0F, 5.0F, 0.0F)       // top gills
			.texOffs(24, 20).addBox(-11.0F, -9.0F, -3.0F, 4.0F, 9.0F, 0.0F)       // side gills
			.texOffs(32, 20).addBox(7.0F, -9.0F, -3.0F, 4.0F, 9.0F, 0.0F),
			// The hinge: the back of the lower jaw's top, block y 8, z 15.
			PartPose.offset(0.0F, 16.0F, 7.0F));
		// The floor of the mouth, on top of the lower jaw (the block model); it stays put.
		mesh.getRoot().addOrReplaceChild("floor",
			CubeListBuilder.create().texOffs(0, 30).addBox(-7.0F, 15.99F, -7.0F, 14.0F, 0.0F, 14.0F),
			PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(final Float open) {
		super.setupAnim(open);
		this.lid.xRot = -open * MAX_OPEN;
	}
}
