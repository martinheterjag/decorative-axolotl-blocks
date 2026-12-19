package decorativeaxolotlblocks.client.vehicle;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** The two kinds of axolotl vehicle and where their vanilla textures are. */
public enum VehicleKind {
	MINECART("minecart", Identifier.withDefaultNamespace("textures/entity/minecart/minecart.png"), 64, 32),
	BOAT("boat", Identifier.withDefaultNamespace("textures/entity/boat/oak.png"), 128, 64);

	private final String folder;
	private final Identifier vanillaTexture;
	private final int vehicleWidth;
	private final int vehicleHeight;

	VehicleKind(String folder, Identifier vanillaTexture, int vehicleWidth, int vehicleHeight) {
		this.folder = folder;
		this.vanillaTexture = vanillaTexture;
		this.vehicleWidth = vehicleWidth;
		this.vehicleHeight = vehicleHeight;
	}

	/** Path of the generated texture below {@code textures/entity/}, and of the model layer. */
	public String path(Axolotl.Variant variant) {
		return folder + "/" + variant.getSerializedName() + "_axolotl";
	}

	public Identifier vanillaTexture() {
		return vanillaTexture;
	}

	/** Width of the vanilla vehicle texture at its normal size; the axolotl texture starts here. */
	public int vehicleWidth() {
		return vehicleWidth;
	}

	public int vehicleHeight() {
		return vehicleHeight;
	}

	/** Where in the combined texture the copy of the axolotl texture starts. */
	public int axolotlU() {
		return vehicleWidth;
	}

	public int textureWidth() {
		return vehicleWidth + 64;
	}

	/** True for pixels that keep the vanilla look: the boat's wooden paddles (u 62..102, v 0..40). */
	public boolean keepsOriginal(int u, int v) {
		return this == BOAT && u >= 62 && u < 102 && v < 40;
	}
}
