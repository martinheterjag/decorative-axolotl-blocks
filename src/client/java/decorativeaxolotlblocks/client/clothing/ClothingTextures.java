package decorativeaxolotlblocks.client.clothing;

import java.io.IOException;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/**
 * Textures for axolotl clothing, painted from the vanilla leather armour and axolotl textures.
 *
 * <ul>
 * <li>Sweater and pants: the leather armour textures in mid green, with the axolotl's face on the
 * chest (copied from the axolotl texture) and a tiny axolotl face on each knee.</li>
 * <li>Hood: the axolotl's skin on the left 64x64, and a copy of the axolotl texture on the right for
 * the gills, like the axolotl vehicles. A small square holds the eye colour.</li>
 * </ul>
 */
public final class ClothingTextures {
	/** Mid green the leather is dyed with. */
	private static final int CLOTH = 0x6FBF4A;
	/** The axolotl head's front face (the head cube is 8x5x5 at texture offset 0, 1). */
	private static final int FACE_U = 5;
	private static final int FACE_V = 6;
	private static final int FACE_W = 8;
	private static final int FACE_H = 5;
	/** A pixel of the top gills, for the gill colour. */
	private static final int GILL_U = 6;
	private static final int GILL_V = 38;
	/** The axolotl's back, for the skin colour of the hood. */
	private static final int SKIN_U = 10;
	private static final int SKIN_V = 11;
	private static final int SKIN_W = 8;
	private static final int SKIN_H = 10;
	/** Where the hood texture keeps the eye colour (an 8x8 square, used by 1x1x1 eye cubes). */
	public static final int HOOD_EYE_U = 56;
	public static final int HOOD_EYE_V = 56;
	/** Where the copy of the axolotl texture starts in the hood texture. */
	public static final int HOOD_AXOLOTL_U = 64;

	private ClothingTextures() {
	}

	public static Identifier armorTexture(String layer, Axolotl.Variant variant) {
		return DecorativeAxolotlBlocks.id("textures/entity/equipment/" + layer + "/" + variant.getSerializedName() + "_axolotl.png");
	}

	public static Identifier hoodTexture(Axolotl.Variant variant) {
		return DecorativeAxolotlBlocks.id("textures/entity/clothing/" + variant.getSerializedName() + "_axolotl_hood.png");
	}

	public static Identifier axolotlTexture(Axolotl.Variant variant) {
		return Identifier.withDefaultNamespace("textures/entity/axolotl/axolotl_" + variant.getSerializedName() + ".png");
	}

	/** Sweater: green leather with the axolotl's face on the chest (front of the body: u 20..28, v 20..32). */
	public static NativeImage sweater(ResourceManager resources, Axolotl.Variant variant) throws IOException {
		NativeImage out = greenLeather(resources, "humanoid");
		try (NativeImage axolotl = GeneratedTexture.read(resources, axolotlTexture(variant))) {
			int s = out.getWidth() / 64;
			int a = Math.max(1, axolotl.getWidth() / 64);
			for (int y = 0; y < FACE_H * s; y++) {
				for (int x = 0; x < FACE_W * s; x++) {
					int pixel = axolotl.getPixel((FACE_U * s + x) * a / s, (FACE_V * s + y) * a / s);
					if (ARGB.alpha(pixel) > 0) {
						out.setPixel(20 * s + x, 23 * s + y, pixel);
					}
				}
			}
		}
		return out;
	}

	/**
	 * Pants: green leather with a tiny axolotl face on each knee (front of the leg: u 4..8, v 20..32;
	 * both legs share it). Four pixels wide: gills, then eyes, then a mouth.
	 */
	public static NativeImage pants(ResourceManager resources, Axolotl.Variant variant) throws IOException {
		NativeImage out = greenLeather(resources, "humanoid_leggings");
		try (NativeImage axolotl = GeneratedTexture.read(resources, axolotlTexture(variant))) {
			int a = Math.max(1, axolotl.getWidth() / 64);
			int skin = axolotl.getPixel((FACE_U + FACE_W / 2) * a, (FACE_V + 1) * a);
			int eye = darkest(axolotl, FACE_U * a, FACE_V * a, FACE_W * a, FACE_H * a);
			int gill = axolotl.getPixel(GILL_U * a, GILL_V * a);
			int mouth = ARGB.scaleRGB(skin, 0.7F);
			int[][] knee = {
				{gill, 0, 0, gill},
				{skin, skin, skin, skin},
				{eye, skin, skin, eye},
				{skin, mouth, mouth, skin},
			};
			int s = out.getWidth() / 64;
			for (int row = 0; row < knee.length; row++) {
				for (int col = 0; col < 4; col++) {
					if (knee[row][col] != 0) {
						fill(out, (4 + col) * s, (23 + row) * s, s, s, knee[row][col]);
					}
				}
			}
		}
		return out;
	}

	/** Hood: axolotl skin on the left 64x64, a copy of the axolotl texture on the right, eye colour at {@link #HOOD_EYE_U}. */
	public static NativeImage hood(ResourceManager resources, Axolotl.Variant variant) throws IOException {
		try (NativeImage axolotl = GeneratedTexture.read(resources, axolotlTexture(variant))) {
			int a = Math.max(1, axolotl.getWidth() / 64);
			NativeImage out = new NativeImage(128 * a, 64 * a, true);
			for (int y = 0; y < 64 * a; y++) {
				for (int x = 0; x < 64 * a; x++) {
					out.setPixel(x, y, axolotl.getPixel(SKIN_U * a + x % (SKIN_W * a), SKIN_V * a + y % (SKIN_H * a)));
					out.setPixel(HOOD_AXOLOTL_U * a + x, y, axolotl.getPixel(x, y));
				}
			}
			fill(out, HOOD_EYE_U * a, HOOD_EYE_V * a, 8 * a, 8 * a, darkest(axolotl, FACE_U * a, FACE_V * a, FACE_W * a, FACE_H * a));
			// The gills and the tail (for the pants) are flat and only textured on one side; give the other side a mirrored copy, as the hood culls back faces.
			int[][] flatFaces = {{3, 37, 8, 3, 11}, {0, 40, 3, 7, 3}, {11, 40, 3, 7, 14}, {2, 31, 12, 5, 14}};
			for (int[] face : flatFaces) {
				mirrorIfEmpty(out, (HOOD_AXOLOTL_U + face[0]) * a, face[1] * a, face[2] * a, face[3] * a, (HOOD_AXOLOTL_U + face[4]) * a);
			}
			return out;
		}
	}

	/** The vanilla leather armour layer dyed mid green, with the undyed leather overlay on top. */
	private static NativeImage greenLeather(ResourceManager resources, String layer) throws IOException {
		try (NativeImage base = GeneratedTexture.read(resources, Identifier.withDefaultNamespace("textures/entity/equipment/" + layer + "/leather.png"));
				NativeImage overlay = GeneratedTexture.read(resources, Identifier.withDefaultNamespace("textures/entity/equipment/" + layer + "/leather_overlay.png"))) {
			NativeImage out = new NativeImage(base.getWidth(), base.getHeight(), true);
			for (int y = 0; y < base.getHeight(); y++) {
				for (int x = 0; x < base.getWidth(); x++) {
					int dyed = ARGB.multiply(base.getPixel(x, y), ARGB.opaque(CLOTH));
					int top = overlay.getPixel(x * overlay.getWidth() / base.getWidth(), y * overlay.getHeight() / base.getHeight());
					out.setPixel(x, y, ARGB.alpha(top) > 0 ? top : dyed);
				}
			}
			return out;
		}
	}

	private static int darkest(NativeImage image, int u, int v, int w, int h) {
		int best = image.getPixel(u, v);
		for (int y = v; y < v + h; y++) {
			for (int x = u; x < u + w; x++) {
				int pixel = image.getPixel(x, y);
				if (ARGB.alpha(pixel) > 0 && brightness(pixel) < brightness(best)) {
					best = pixel;
				}
			}
		}
		return best;
	}

	private static int brightness(int argb) {
		return ARGB.red(argb) + ARGB.green(argb) + ARGB.blue(argb);
	}

	private static void fill(NativeImage image, int x0, int y0, int w, int h, int argb) {
		for (int y = y0; y < y0 + h; y++) {
			for (int x = x0; x < x0 + w; x++) {
				image.setPixel(x, y, argb);
			}
		}
	}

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
}
