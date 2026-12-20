package decorativeaxolotlblocks.client.cushion;

import java.io.IOException;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.client.clothing.ClothingTextures;
import decorativeaxolotlblocks.client.clothing.GeneratedTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/**
 * Paints the cushion texture by stretching each face of the axolotl texture over the matching face
 * of {@link AxolotlCushionModel}, whose boxes are a different size from the axolotl's.
 */
public final class AxolotlCushionTexture {
	private AxolotlCushionTexture() {
	}

	public static Identifier id(Axolotl.Variant variant) {
		return DecorativeAxolotlBlocks.id("textures/entity/cushion/" + variant.getSerializedName() + "_axolotl_cushion.png");
	}

	public static NativeImage paint(ResourceManager resources, Axolotl.Variant variant) throws IOException {
		try (NativeImage axolotl = GeneratedTexture.read(resources, ClothingTextures.axolotlTexture(variant))) {
			int a = Math.max(1, axolotl.getWidth() / 64);
			NativeImage out = new NativeImage(64, 64, true);
			Painter p = new Painter(axolotl, out, a);
			// Body 14x4x12 at (0, 0), from the axolotl's body 8x4x10 at (0, 11).
			p.copy(10, 11, 8, 10, 12, 0, 14, 12, false);   // top: back
			p.copy(18, 11, 8, 10, 26, 0, 14, 12, false);   // bottom: belly
			p.copy(0, 21, 10, 4, 0, 12, 12, 4, false);     // west
			p.copy(10, 21, 8, 4, 12, 12, 14, 4, false);    // north
			p.copy(18, 21, 10, 4, 26, 12, 12, 4, false);   // east
			p.copy(28, 21, 8, 4, 38, 12, 14, 4, false);    // south
			// Head 12x4x4 at (0, 16), from the axolotl's head 8x5x5 at (0, 1).
			p.copy(5, 1, 8, 5, 4, 16, 12, 4, false);       // top
			p.copy(13, 1, 8, 5, 16, 16, 12, 4, false);     // bottom
			p.copy(0, 6, 5, 5, 0, 20, 4, 4, false);        // west
			p.copy(5, 6, 8, 5, 4, 20, 12, 4, false);       // north: the face
			p.copy(13, 6, 5, 5, 16, 20, 4, 4, false);      // east
			p.copy(18, 6, 8, 5, 20, 20, 12, 4, false);     // south
			// Flat parts get the same picture, mirrored, on their back.
			p.copy(3, 37, 8, 3, 0, 24, 12, 5, false);      // top gills
			p.copy(3, 37, 8, 3, 12, 24, 12, 5, true);
			p.copy(0, 40, 3, 7, 24, 24, 3, 7, false);      // side gills
			p.copy(0, 40, 3, 7, 27, 24, 3, 7, true);
			p.copy(11, 40, 3, 7, 30, 24, 3, 7, false);
			p.copy(11, 40, 3, 7, 33, 24, 3, 7, true);
			p.copy(2, 13, 3, 5, 39, 24, 4, 3, false);      // legs, top and bottom
			p.copy(2, 13, 3, 5, 43, 24, 4, 3, true);
			p.copy(2, 31, 12, 5, 0, 40, 8, 4, false);      // tail, both sides
			p.copy(2, 31, 12, 5, 8, 40, 8, 4, true);
			return out;
		}
	}

	private record Painter(NativeImage from, NativeImage to, int scale) {
		/** Stretches a w x h area of the axolotl texture over a dw x dh area, optionally mirrored left to right. */
		void copy(int u, int v, int w, int h, int du, int dv, int dw, int dh, boolean mirror) {
			for (int y = 0; y < dh; y++) {
				for (int x = 0; x < dw; x++) {
					int sx = (mirror ? dw - 1 - x : x) * w * scale / dw;
					int sy = y * h * scale / dh;
					to.setPixel(du + x, dv + y, from.getPixel(u * scale + sx, v * scale + sy));
				}
			}
		}
	}
}
