package decorativeaxolotlblocks.client.mob;

import java.io.IOException;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.client.clothing.GeneratedTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;

/**
 * Body textures of the axolotl mobs, recoloured from the vanilla mobs' textures whenever resources
 * load: each pixel takes the mob's colour, as light or dark as the pixel was.
 */
public enum MobTextures {
	COW("cow/cow_temperate", 0xFFD25A, 0.35F, 0.9F),
	HORSE("horse/horse_white", 0x6FE3EC, 0.1F, 0.95F),
	TURTLE("turtle/turtle", 0xA0704A, 0.3F, 1.0F),
	// Endermen are nearly black: lift them a lot.
	ENDERLOTL("enderman/enderman", 0xF4A6C8, 0.55F, 3.0F);

	private final String vanilla;
	private final int colour;
	private final float base;
	private final float gain;

	MobTextures(final String vanilla, final int colour, final float base, final float gain) {
		this.vanilla = vanilla;
		this.colour = colour;
		this.base = base;
		this.gain = gain;
	}

	public Identifier id(boolean baby) {
		return DecorativeAxolotlBlocks.id("textures/entity/mob/axolotl_" + name().toLowerCase(java.util.Locale.ROOT) + (baby ? "_baby" : "") + ".png");
	}

	/** Endermen have no baby texture. */
	public boolean hasBaby() {
		return this != ENDERLOTL;
	}

	public NativeImage paint(ResourceManager resources, boolean baby) throws IOException {
		NativeImage image = GeneratedTexture.read(resources, Identifier.withDefaultNamespace("textures/entity/" + vanilla + (baby ? "_baby" : "") + ".png"));
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				int pixel = image.getPixel(x, y);
				if (ARGB.alpha(pixel) == 0) {
					continue;
				}
				float light = (0.3F * ARGB.red(pixel) + 0.59F * ARGB.green(pixel) + 0.11F * ARGB.blue(pixel)) / 255.0F;
				float k = base + gain * light;
				image.setPixel(x, y, ARGB.color(ARGB.alpha(pixel), channel(ARGB.red(colour) * k), channel(ARGB.green(colour) * k), channel(ARGB.blue(colour) * k)));
			}
		}
		return image;
	}

	private static int channel(float value) {
		return Math.max(0, Math.min(255, Math.round(value)));
	}
}
