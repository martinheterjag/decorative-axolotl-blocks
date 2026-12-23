import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Makes the Axolotl Dragon's textures from the ender dragon's: the black body turns axolotl pink, the
 * wing membranes a paler pink, the grey bones and spikes the deep pink of axolotl gills, and the
 * glowing purple eyes gold. The shading of the original is kept. Then it paints the big axolotl head
 * that replaces the dragon's (AxolotlDragonModel) into a part of the texture the dragon leaves empty.
 *
 * Usage: java tools/MakeDragonTexture.java <vanilla enderdragon texture dir> <output dir>
 */
public class MakeDragonTexture {
	public static void main(String[] args) throws Exception {
		File in = new File(args[0]);
		File out = new File(args[1]);
		BufferedImage body = ImageIO.read(new File(in, "dragon.png"));
		BufferedImage eyes = ImageIO.read(new File(in, "dragon_eyes.png"));
		BufferedImage pink = recolour(body, false);
		paintHead(pink);
		ImageIO.write(pink, "png", new File(out, "axolotl_dragon.png"));
		BufferedImage glow = recolour(eyes, true);
		clear(glow); // the dragon's eyes are gone with its head
		// A glint in each axolotl eye.
		glow.setRGB(HEAD_FRONT_U + 4, HEAD_FRONT_V + 4, 0xFFFFFFFF);
		glow.setRGB(HEAD_FRONT_U + 26, HEAD_FRONT_V + 4, 0xFFFFFFFF);
		ImageIO.write(glow, "png", new File(out, "axolotl_dragon_eyes.png"));
	}

	// Box texture positions, as in AxolotlDragonModel. A box w x h x d at (u, v) has its top at
	// (u + d, v), its bottom at (u + d + w, v), and its sides in a row below, the front at (u + d, v + d).
	static final int HEAD_U = 60, HEAD_V = 172, HEAD_W = 32, HEAD_H = 14, HEAD_D = 24;
	static final int JAW_U = 60, JAW_V = 212, JAW_W = 30, JAW_H = 6, JAW_D = 24;
	static final int GILL_U = 176, GILL_V = 172;
	static final int HEAD_FRONT_U = HEAD_U + HEAD_D, HEAD_FRONT_V = HEAD_V + HEAD_D;

	static final int PINK = 0xF4A6C8, DARK_PINK = 0xE07FAE, MOUTH = 0xB8436E, GILL = 0xD6488A, GILL_TIP = 0xF07AB0, EYE = 0x24101C;

	static void clear(BufferedImage image) {
		for (int y = 0; y < image.getHeight(); y++) {
			for (int x = 0; x < image.getWidth(); x++) {
				image.setRGB(x, y, 0);
			}
		}
	}

	static void fill(BufferedImage image, int x0, int y0, int w, int h, int rgb, java.util.Random random, int noise) {
		for (int y = y0; y < y0 + h; y++) {
			for (int x = x0; x < x0 + w; x++) {
				int n = noise == 0 ? 0 : random.nextInt(2 * noise + 1) - noise;
				int r = clamp((rgb >> 16 & 255) + n), g = clamp((rgb >> 8 & 255) + n), b = clamp((rgb & 255) + n);
				image.setRGB(x, y, 0xFF000000 | r << 16 | g << 8 | b);
			}
		}
	}

	static int clamp(int v) {
		return Math.max(0, Math.min(255, v));
	}

	static void paintHead(BufferedImage image) {
		java.util.Random random = new java.util.Random(4242);
		// The head: pink all over, a few darker spots on top, the mouth's roof underneath, and eyes.
		fill(image, HEAD_U, HEAD_V, 2 * (HEAD_D + HEAD_W), HEAD_D + HEAD_H, PINK, random, 6);
		for (int i = 0; i < 14; i++) {
			int x = HEAD_U + HEAD_D + 2 + random.nextInt(HEAD_W - 5);
			int y = HEAD_V + 2 + random.nextInt(HEAD_D - 5);
			fill(image, x, y, 2, 2, DARK_PINK, random, 4);
		}
		fill(image, HEAD_U + HEAD_D + HEAD_W, HEAD_V, HEAD_W, HEAD_D, MOUTH, random, 6);
		fill(image, HEAD_FRONT_U + 3, HEAD_FRONT_V + 3, 4, 4, EYE, random, 0);
		fill(image, HEAD_FRONT_U + HEAD_W - 7, HEAD_FRONT_V + 3, 4, 4, EYE, random, 0);
		image.setRGB(HEAD_FRONT_U + 4, HEAD_FRONT_V + 4, 0xFFFFFFFF);
		image.setRGB(HEAD_FRONT_U + HEAD_W - 6, HEAD_FRONT_V + 4, 0xFFFFFFFF);
		// A pale chin with the line of a smile, and the inside of the mouth on top of the jaw.
		fill(image, JAW_U, JAW_V, 2 * (JAW_D + JAW_W), JAW_D + JAW_H, 0xF8BCD6, random, 5);
		fill(image, JAW_U + JAW_D, JAW_V, JAW_W, JAW_D, MOUTH, random, 6);
		fill(image, JAW_U + JAW_D, JAW_V + JAW_D, JAW_W, 1, 0x8C2F55, random, 0);
		// Gills: deep pink, paler at the tips.
		int[][] gills = {{8, 4, 4}, {10, 4, 4}, {4, 10, 4}};
		int v = GILL_V;
		for (int[] g : gills) {
			int w = g[0], h = g[1], d = g[2];
			fill(image, GILL_U, v, 2 * (d + w), d + h, GILL, random, 8);
			// Feathery stripes across.
			for (int x = GILL_U; x < GILL_U + 2 * (d + w); x += 2) {
				fill(image, x, v + d, 1, h, GILL_TIP, random, 6);
			}
			v += d + h;
		}
	}

	static BufferedImage recolour(BufferedImage src, boolean eyes) {
		BufferedImage dst = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < src.getHeight(); y++) {
			for (int x = 0; x < src.getWidth(); x++) {
				int argb = src.getRGB(x, y);
				int a = argb >>> 24;
				if (a == 0) {
					continue;
				}
				int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
				float lum = (0.3F * r + 0.59F * g + 0.11F * b) / 255.0F;
				boolean purple = r - g > 60 && b - g > 60;
				int[] base;
				float shade;
				if (eyes || purple) {
					base = eyes ? new int[] {255, 214, 90} : new int[] {60, 24, 44};
					shade = 0.75F + 0.5F * lum;
				} else if (lum < 0.07F) {
					base = new int[] {255, 196, 218}; // wing membrane
					shade = 0.85F + 2.0F * lum;
				} else if (lum < 0.3F) {
					base = new int[] {244, 150, 190}; // body
					shade = 0.55F + 3.0F * lum;
				} else {
					base = new int[] {214, 72, 136}; // bones and spikes: gill pink
					shade = 0.4F + 1.0F * lum;
				}
				int nr = Math.min(255, Math.round(base[0] * shade));
				int ng = Math.min(255, Math.round(base[1] * shade));
				int nb = Math.min(255, Math.round(base[2] * shade));
				dst.setRGB(x, y, a << 24 | nr << 16 | ng << 8 | nb);
			}
		}
		return dst;
	}
}
