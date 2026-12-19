package decorativeaxolotlblocks.client.vehicle;

import java.io.IOException;
import java.io.InputStream;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/**
 * Texture of an axolotl minecart or boat, built from vanilla textures when resources load, so it
 * follows resource packs.
 *
 * <p>The left part is the vehicle's own texture recoloured with the axolotl's skin: every pixel keeps
 * the vehicle's light and shade, but takes its colour from the axolotl's back. Boat paddles are kept
 * as they are. The right part ({@link VehicleKind#axolotlU} onwards) is a copy of the axolotl texture,
 * for the head, gills, legs and tail, with both sides of the flat parts textured.
 */
public class AxolotlVehicleTexture extends ReloadableTexture {
	/** The axolotl's back (the top face of its body cube) in the 64x64 axolotl texture. */
	private static final int SKIN_U = 10;
	private static final int SKIN_V = 11;
	private static final int SKIN_W = 8;
	private static final int SKIN_H = 10;

	/**
	 * Flat parts of the axolotl model ({u, v, width, height} of the textured face, then u of the face on
	 * the other side). The vanilla texture leaves the other side empty, as vanilla draws the textured face
	 * from both sides. Axolotl vehicles cull back faces to avoid flicker, so the empty side gets a mirrored
	 * copy of the textured one: the tail, the top gills and the left and right gills.
	 */
	private static final int[][] FLAT_FACES = {
		{2, 31, 12, 5, 14},
		{3, 37, 8, 3, 11},
		{0, 40, 3, 7, 3},
		{11, 40, 3, 7, 14},
	};

	private final VehicleKind kind;
	private final Axolotl.Variant variant;

	public AxolotlVehicleTexture(final VehicleKind kind, final Axolotl.Variant variant) {
		super(id(kind, variant));
		this.kind = kind;
		this.variant = variant;
	}

	public static Identifier id(final VehicleKind kind, final Axolotl.Variant variant) {
		return DecorativeAxolotlBlocks.id("textures/entity/" + kind.path(variant) + ".png");
	}

	@Override
	public TextureContents loadContents(final ResourceManager resources) throws IOException {
		Identifier axolotlId = Identifier.withDefaultNamespace("textures/entity/axolotl/axolotl_" + variant.getSerializedName() + ".png");
		try (NativeImage axolotl = read(resources, axolotlId); NativeImage vehicle = read(resources, kind.vanillaTexture())) {
			int scale = Math.max(1, axolotl.getWidth() / 64);
			int vehicleW = kind.vehicleWidth();
			int vehicleH = kind.vehicleHeight();
			NativeImage out = new NativeImage((vehicleW + 64) * scale, 64 * scale, true);

			float reference = averageLuminance(vehicle);
			for (int y = 0; y < vehicleH * scale; y++) {
				for (int x = 0; x < vehicleW * scale; x++) {
					int sx = x * vehicle.getWidth() / (vehicleW * scale);
					int sy = y * vehicle.getHeight() / (vehicleH * scale);
					int source = vehicle.getPixel(sx, sy);
					if (kind.keepsOriginal(x / scale, y / scale)) {
						out.setPixel(x, y, source);
						continue;
					}
					int skin = axolotl.getPixel((SKIN_U * scale) + (x % (SKIN_W * scale)), (SKIN_V * scale) + (y % (SKIN_H * scale)));
					float shade = Math.min(1.6F, luminance(source) / reference);
					out.setPixel(x, y, ARGB.color(ARGB.alpha(source),
						clamp(ARGB.red(skin) * shade), clamp(ARGB.green(skin) * shade), clamp(ARGB.blue(skin) * shade)));
				}
			}
			for (int y = 0; y < 64 * scale; y++) {
				for (int x = 0; x < 64 * scale; x++) {
					out.setPixel(vehicleW * scale + x, y, axolotl.getPixel(x * axolotl.getWidth() / (64 * scale), y * axolotl.getHeight() / (64 * scale)));
				}
			}
			int axolotlX = vehicleW * scale;
			for (int[] face : FLAT_FACES) {
				mirrorIfEmpty(out, axolotlX + face[0] * scale, face[1] * scale, face[2] * scale, face[3] * scale, axolotlX + face[4] * scale);
			}
			return new TextureContents(out, null);
		}
	}

	private static NativeImage read(ResourceManager resources, Identifier id) throws IOException {
		try (InputStream in = resources.getResourceOrThrow(id).open()) {
			return NativeImage.read(in);
		}
	}

	/** Copies the face at {@code u} mirrored left to right onto the face at {@code targetU}, if that one is fully transparent. */
	private static void mirrorIfEmpty(NativeImage image, int u, int v, int width, int height, int targetU) {
		for (int y = v; y < v + height; y++) {
			for (int x = targetU; x < targetU + width; x++) {
				if (ARGB.alpha(image.getPixel(x, y)) > 0) {
					return;
				}
			}
		}
		for (int y = v; y < v + height; y++) {
			for (int x = 0; x < width; x++) {
				image.setPixel(targetU + x, y, image.getPixel(u + width - 1 - x, y));
			}
		}
	}

	private static float luminance(int argb) {
		return 0.299F * ARGB.red(argb) + 0.587F * ARGB.green(argb) + 0.114F * ARGB.blue(argb);
	}

	private static float averageLuminance(NativeImage image) {
		double sum = 0;
		int count = 0;
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int pixel = image.getPixel(x, y);
				if (ARGB.alpha(pixel) > 0) {
					sum += luminance(pixel);
					count++;
				}
			}
		}
		return count == 0 ? 128.0F : Math.max(1.0F, (float) (sum / count));
	}

	private static int clamp(float value) {
		return Math.max(0, Math.min(255, Math.round(value)));
	}
}
