package decorativeaxolotlblocks.client.dragon;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;

/**
 * The Axolotl Dragon's model: the ender dragon's, with a big axolotl head in place of the dragon's.
 * The head is wide and flat with black eyes, a jaw that opens as the wings beat, and three gills on
 * each side. Its texture lies in a part of the dragon texture the dragon leaves empty (see
 * tools/MakeDragonTexture.java, which paints it).
 */
public final class AxolotlDragonModel {
	// Texture positions of the head's boxes, shared with tools/MakeDragonTexture.java.
	static final int HEAD_U = 60, HEAD_V = 172;
	static final int JAW_U = 60, JAW_V = 212;
	static final int GILL_U = 176, GILL_V = 172;

	private AxolotlDragonModel() {
	}

	public static LayerDefinition createLayer() {
		return EnderDragonModel.createBodyLayer().apply(mesh -> {
			PartDefinition root = mesh.getRoot();
			// Where the dragon's head sits; the model moves it there every frame anyway.
			PartDefinition head = root.addOrReplaceChild("head", gills(CubeListBuilder.create()
				.texOffs(HEAD_U, HEAD_V).addBox(-16.0F, -12.0F, -22.0F, 32, 14, 24)), PartPose.offset(0.0F, 20.0F, -62.0F));
			head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(JAW_U, JAW_V).addBox(-15.0F, 0.0F, -24.0F, 30, 6, 24),
				PartPose.offset(0.0F, 2.0F, 2.0F));
			return mesh;
		});
	}

	/** Three gills on each side, sticking out and up from the back of the head, as on an axolotl. */
	private static CubeListBuilder gills(CubeListBuilder builder) {
		for (int side = -1; side <= 1; side += 2) {
			boolean mirror = side < 0;
			builder.mirror(mirror);
			// Lower and middle gills out sideways, the top one straight up.
			builder.texOffs(GILL_U, GILL_V).addBox(side > 0 ? 16.0F : -24.0F, -4.0F, -6.0F, 8, 4, 4);
			builder.texOffs(GILL_U, GILL_V + 8).addBox(side > 0 ? 16.0F : -26.0F, -11.0F, -6.0F, 10, 4, 4);
			builder.texOffs(GILL_U, GILL_V + 16).addBox(side > 0 ? 11.0F : -15.0F, -22.0F, -6.0F, 4, 10, 4);
		}
		return builder.mirror(false);
	}
}
