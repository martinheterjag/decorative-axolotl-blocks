import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Draws the Axolotl Chiseled Stone texture: grey stone with a bevelled edge and an axolotl face with
 * its gills cut into it. The cut is shadowed along its upper edge and lit along the stone just below.
 *
 * Usage: java tools/MakeChiseledStoneTexture.java <out.png>
 */
public class MakeChiseledStoneTexture {
	private static final String[] CARVING = {
		"................",
		"................",
		"................",
		".#............#.",
		"..#..........#..",
		"...#.######.#...",
		".##.#......#.##.",
		"....#.#..#.#....",
		".##.#......#.##.",
		"....#......#....",
		"....#..##..#....",
		".....######.....",
		"................",
		"................",
		"................",
		"................",
	};

	public static void main(String[] args) throws Exception {
		Random random = new Random(1_000_003L);
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		double[][] grey = new double[16][16];
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				grey[y][x] = 124 + random.nextGaussian() * 7;
			}
		}
		// A few lighter and darker specks, as in stone.
		for (int i = 0; i < 14; i++) {
			int x = random.nextInt(16);
			int y = random.nextInt(16);
			grey[y][x] += random.nextBoolean() ? 14 : -14;
		}
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				double g = grey[y][x];
				boolean carved = carved(x, y);
				if (carved) {
					g *= carved(x, y - 1) ? 0.66 : 0.5;
				} else if (carved(x, y - 1)) {
					g *= 1.18;
				}
				// Bevelled edge: lit top and left, shadowed bottom and right.
				if (y == 0 || x == 0) {
					g *= 1.16;
				} else if (y == 15 || x == 15) {
					g *= 0.72;
				} else if (y == 1 || x == 1) {
					g *= 1.06;
				} else if (y == 14 || x == 14) {
					g *= 0.86;
				}
				int v = (int) Math.max(0, Math.min(255, Math.round(g)));
				image.setRGB(x, y, 0xFF000000 | v << 16 | v << 8 | v);
			}
		}
		ImageIO.write(image, "png", new File(args[0]));
	}

	private static boolean carved(int x, int y) {
		return y >= 0 && y < 16 && x >= 0 && x < 16 && CARVING[y].charAt(x) == '#';
	}
}
