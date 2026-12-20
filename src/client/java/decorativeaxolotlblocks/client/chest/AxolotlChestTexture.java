package decorativeaxolotlblocks.client.chest;

import java.io.IOException;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.client.clothing.ClothingTextures;
import decorativeaxolotlblocks.client.clothing.GeneratedTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** Paints the chest lid's texture by stretching the axolotl head's faces over the boxes of {@link AxolotlChestLidModel}. */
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
			GeneratedTexture.stretch(axolotl, a, 13, 1, 8, 5, out, 28, 0, 14, 14, false);   // underneath: the roof of the mouth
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
			return out;
		}
	}
}
