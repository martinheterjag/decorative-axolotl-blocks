package decorativeaxolotlblocks.client.vehicle;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.cart.MinecartModel;

/**
 * Model layers for axolotl vehicles: the vanilla minecart or boat with an axolotl's head (with gills),
 * four legs and tail added. The axolotl parts use the same shapes as the vanilla axolotl model, and
 * texture coordinates in the copy of the axolotl texture to the right of the vehicle texture
 * (see {@link AxolotlVehicleTexture}).
 */
public final class AxolotlVehicleModels {
	private static final CubeDeformation FUDGE = new CubeDeformation(0.001F);

	private AxolotlVehicleModels() {
	}

	public static LayerDefinition minecart() {
		MeshDefinition mesh = meshOf(MinecartModel.createBodyLayer());
		// The cart is 20 px long along x, 16 px wide along z, with its rim at y=-5 (y points down).
		// Turned so the axolotl looks towards -x.
		addAxolotl(mesh.getRoot(), VehicleKind.MINECART.axolotlU(), (float) (Math.PI / 2), -4.0F, 9.5F, 8.5F, 5.0F, -1.0F);
		return LayerDefinition.create(mesh, VehicleKind.MINECART.textureWidth(), 64);
	}

	public static LayerDefinition boat() {
		MeshDefinition mesh = meshOf(BoatModel.createBoatModel());
		// The boat is 30 px long along x with its bow at +x, 18 px wide along z, with its rim at y=-3.
		// Turned so the axolotl looks towards the bow. The legs hang down outside the hull, clear of the paddles.
		addAxolotl(mesh.getRoot(), VehicleKind.BOAT.axolotlU(), (float) (-Math.PI / 2), -3.0F, 15.0F, 10.0F, 9.0F, 0.0F);
		return LayerDefinition.create(mesh, VehicleKind.BOAT.textureWidth(), 64);
	}

	private static MeshDefinition meshOf(LayerDefinition layer) {
		MeshDefinition[] mesh = new MeshDefinition[1];
		layer.apply(m -> {
			mesh[0] = m;
			return m;
		});
		return mesh[0];
	}

	/**
	 * Adds the axolotl parts under a part turned by {@code yRot}, in the axolotl's own coordinates
	 * (looking towards -z, y down).
	 *
	 * @param u where the axolotl texture starts in the combined texture
	 * @param headY height of the head and tail pivots
	 * @param halfLength distance from the middle to the head and tail pivots
	 * @param legX distance from the middle to the legs, sideways
	 * @param legZ distance from the middle to the front and hind legs
	 * @param legY height of the top of the legs
	 */
	private static void addAxolotl(PartDefinition root, int u, float yRot, float headY, float halfLength, float legX, float legZ, float legY) {
		PartDefinition axolotl = root.addOrReplaceChild("axolotl", CubeListBuilder.create(), PartPose.rotation(0.0F, yRot, 0.0F));
		PartDefinition head = axolotl.addOrReplaceChild("head",
			CubeListBuilder.create().texOffs(u, 1).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 5.0F, FUDGE), PartPose.offset(0.0F, headY, -halfLength));
		head.addOrReplaceChild("top_gills",
			CubeListBuilder.create().texOffs(u + 3, 37).addBox(-4.0F, -3.0F, 0.0F, 8.0F, 3.0F, 0.0F, FUDGE), PartPose.offset(0.0F, -3.0F, -1.0F));
		head.addOrReplaceChild("left_gills",
			CubeListBuilder.create().texOffs(u, 40).addBox(-3.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, FUDGE), PartPose.offset(-4.0F, 0.0F, -1.0F));
		head.addOrReplaceChild("right_gills",
			CubeListBuilder.create().texOffs(u + 11, 40).addBox(0.0F, -5.0F, 0.0F, 3.0F, 7.0F, 0.0F, FUDGE), PartPose.offset(4.0F, 0.0F, -1.0F));
		axolotl.addOrReplaceChild("tail",
			CubeListBuilder.create().texOffs(u + 2, 19).addBox(0.0F, -3.0F, 0.0F, 0.0F, 5.0F, 12.0F), PartPose.offset(0.0F, headY, halfLength));
		// Legs are flat; turned a quarter so they are seen from the side.
		CubeListBuilder leg = CubeListBuilder.create().texOffs(u + 2, 13).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F, FUDGE);
		float quarter = (float) (Math.PI / 2);
		axolotl.addOrReplaceChild("right_front_leg", leg, PartPose.offsetAndRotation(-legX, legY, -legZ, 0.0F, quarter, 0.0F));
		axolotl.addOrReplaceChild("left_front_leg", leg, PartPose.offsetAndRotation(legX, legY, -legZ, 0.0F, quarter, 0.0F));
		axolotl.addOrReplaceChild("right_hind_leg", leg, PartPose.offsetAndRotation(-legX, legY, legZ, 0.0F, quarter, 0.0F));
		axolotl.addOrReplaceChild("left_hind_leg", leg, PartPose.offsetAndRotation(legX, legY, legZ, 0.0F, quarter, 0.0F));
	}
}
