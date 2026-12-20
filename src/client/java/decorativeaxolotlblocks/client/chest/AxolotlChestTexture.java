package decorativeaxolotlblocks.client.chest;

import java.io.IOException;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.client.clothing.ClothingTextures;
import decorativeaxolotlblocks.client.clothing.GeneratedTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/**
 * Paints the texture of {@link AxolotlChestLidModel}: the axolotl head's faces stretched over the upper jaw,
 * and the inside of the mouth from the inside of a vanilla chest, dyed the axolotl's colour.
 */
public final class AxolotlChestTexture {
	private AxolotlChestTexture() {
	}

	public static Identifier id(Axolotl.Variant variant) {
		return DecorativeAxolotlBlocks.id("textures/entity/chest/" + variant.getSerializedName() + "_axolotl_chest_lid.png");
	}

	public static NativeImage paint(ResourceManager resources, Axolotl.Variant variant) throws IOException {
		try (NativeImage axolotl = GeneratedTexture.read(resources, ClothingTextures.axolotlTexture(variant))) {
			int a = Math.max(1, axolotl.getWidth() / 64);
			NativeImage out = new NativeImage(64, 64, true);
			// Upper jaw 14x6x14 at (0, 0), from the axolotl's head 8x5x5 at (0, 1).
			GeneratedTexture.stretch(axolotl, a, 5, 1, 8, 5, out, 14, 0, 14, 14, false);    // top
			GeneratedTexture.stretch(axolotl, a, 0, 6, 5, 5, out, 0, 14, 14, 6, false);     // west
			GeneratedTexture.stretch(axolotl, a, 5, 6, 8, 5, out, 14, 14, 14, 6, false);    // north: the face
			GeneratedTexture.stretch(axolotl, a, 13, 6, 5, 5, out, 28, 14, 14, 6, false);   // east
			GeneratedTexture.stretch(axolotl, a, 18, 6, 8, 5, out, 42, 14, 14, 6, false);   // south
			// Gills, the same picture on both sides.
			GeneratedTexture.stretch(axolotl, a, 3, 37, 8, 3, out, 0, 20, 12, 5, false);
			GeneratedTexture.stretch(axolotl, a, 3, 37, 8, 3, out, 12, 20, 12, 5, true);
			GeneratedTexture.stretch(axolotl, a, 0, 40, 3, 7, out, 24, 20, 4, 9, false);
			GeneratedTexture.stretch(axolotl, a, 0, 40, 3, 7, out, 28, 20, 4, 9, true);
			GeneratedTexture.stretch(axolotl, a, 11, 40, 3, 7, out, 32, 20, 4, 9, false);
			GeneratedTexture.stretch(axolotl, a, 11, 40, 3, 7, out, 36, 20, 4, 9, true);
			// Inside the mouth: the inside of a vanilla chest, dyed the axolotl's colour.
			int skin = averageColour(axolotl, 10 * a, 11 * a, 8 * a, 10 * a);
			try (NativeImage chest = GeneratedTexture.read(resources, VANILLA_CHEST)) {
				int c = Math.max(1, chest.getWidth() / 64);
				dye(chest, c, 28, 0, out, 28, 0, skin);    // underneath the upper jaw: the lid's inside
				dye(chest, c, 28, 19, out, 14, 30, skin);  // the floor, with the chest's rim around it
			}
			return out;
		}
	}

	private static final Identifier VANILLA_CHEST = Identifier.withDefaultNamespace("textures/entity/chest/normal.png");

	/**
	 * Copies a 14x14 area of the vanilla chest texture, keeping how light each pixel is but giving it
	 * the colour {@code colour}: the lightest wood gets the colour itself, darker wood a darker shade.
	 */
	private static void dye(NativeImage chest, int scale, int u, int v, NativeImage to, int du, int dv, int colour) {
		float lightest = 0.0F;
		for (int y = 0; y < 14; y++) {
			for (int x = 0; x < 14; x++) {
				lightest = Math.max(lightest, luminance(chest.getPixel((u + x) * scale, (v + y) * scale)));
			}
		}
		for (int y = 0; y < 14; y++) {
			for (int x = 0; x < 14; x++) {
				float shade = lightest > 0.0F ? luminance(chest.getPixel((u + x) * scale, (v + y) * scale)) / lightest : 1.0F;
				to.setPixel(du + x, dv + y, ARGB.opaque(ARGB.scaleRGB(colour, shade)));
			}
		}
	}

	private static float luminance(int argb) {
		return (0.299F * ARGB.red(argb) + 0.587F * ARGB.green(argb) + 0.114F * ARGB.blue(argb)) / 255.0F;
	}

	/** The average colour of the opaque pixels in an area: the axolotl's skin colour, taken from its back. */
	private static int averageColour(NativeImage image, int u, int v, int w, int h) {
		long r = 0;
		long g = 0;
		long b = 0;
		int n = 0;
		for (int y = v; y < v + h; y++) {
			for (int x = u; x < u + w; x++) {
				int pixel = image.getPixel(x, y);
				if (ARGB.alpha(pixel) > 0) {
					r += ARGB.red(pixel);
					g += ARGB.green(pixel);
					b += ARGB.blue(pixel);
					n++;
				}
			}
		}
		return n == 0 ? 0xFFFFFFFF : ARGB.color(255, (int) (r / n), (int) (g / n), (int) (b / n));
	}
}
