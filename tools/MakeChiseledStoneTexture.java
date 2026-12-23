import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Draws the Axolotl Chiseled Stone texture: grey stone with a bevelled edge and an axolotl face with
 * its gills cut into it. The cut is shadowed along its upper edge and lit along the stone just below.
 *
 * With "sandstone" it draws Axolotl Chiseled Sandstone instead: the same carving in sandstone, with
 * smoother grain and a band along the top and bottom, like chiseled sandstone.
 *
 * Usage: java tools/MakeChiseledStoneTexture.java <out.png> [sandstone]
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
		boolean sandstone = args.length > 1 && args[1].equals("sandstone");
		Random random = new Random(1_000_003L);
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		double[][] grey = new double[16][16];
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				grey[y][x] = 124 + random.nextGaussian() * (sandstone ? 3.5 : 7);
			}
		}
		// A few lighter and darker specks, as in stone.
		for (int i = 0; i < (sandstone ? 6 : 14); i++) {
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
				if (sandstone && (y == 2 || y == 13)) {
					// The bands of chiseled sandstone: a groove along the top and bottom.
					g *= 0.8;
				}
				int rgb;
				if (sandstone) {
					// Vanilla sandstone's colour, as bright as the grey would be.
					double k = g / 124.0;
					rgb = channel(216 * k) << 16 | channel(203 * k) << 8 | channel(156 * k);
				} else {
					int v = channel(g);
					rgb = v << 16 | v << 8 | v;
				}
				image.setRGB(x, y, 0xFF000000 | rgb);
			}
		}
		ImageIO.write(image, "png", new File(args[0]));
	}

	private static int channel(double value) {
		return (int) Math.max(0, Math.min(255, Math.round(value)));
	}

	private static boolean carved(int x, int y) {
		return y >= 0 && y < 16 && x >= 0 && x < 16 && CARVING[y].charAt(x) == '#';
	}
}
