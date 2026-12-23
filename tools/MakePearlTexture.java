import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/**
 * Draws the axolotl pearl's item texture: a round pink pearl with a darker core, a highlight and three
 * little gills on each side, like an axolotl's. Our own drawing, in the spirit of the ender pearl.
 *
 * <pre>java tools/MakePearlTexture.java src/main/resources/assets/decorative_axolotl_blocks/textures/item/axolotl_pearl.png</pre>
 */
public class MakePearlTexture {
	private static final int SIZE = 16;

	public static void main(String[] args) throws Exception {
		BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
		double cx = 7.5;
		double cy = 8.0;
		double radius = 5.2;
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				double dx = x + 0.5 - cx;
				double dy = y + 0.5 - cy;
				double r = Math.sqrt(dx * dx + dy * dy) / radius;
				if (r > 1.0) {
					continue;
				}
				// Light from the top left; a deep magenta core, as the ender pearl has a dark green one.
				double light = 0.55 + 0.45 * Math.max(0, 1 - Math.hypot(dx + 2, dy + 2) / (radius * 1.6));
				double core = Math.max(0, 1 - Math.hypot(dx - 0.6, dy - 0.6) / 2.6);
				int red = clamp((250 - 70 * core) * light);
				int green = clamp((150 - 110 * core) * light);
				int blue = clamp((200 - 40 * core) * light);
				if (r > 0.82) {
					// A darker rim.
					red = clamp(red * 0.7);
					green = clamp(green * 0.6);
					blue = clamp(blue * 0.7);
				}
				out.setRGB(x, y, 0xFF000000 | red << 16 | green << 8 | blue);
			}
		}
		// A white highlight.
		set(out, 5, 5, 0xFFFFF4FA);
		set(out, 6, 5, 0xFFFFD6EC);
		set(out, 5, 6, 0xFFFFD6EC);
		// Gills: three short strands on each side, in the dark pink of the axolotl's gills.
		int gill = 0xFFC2366E;
		int tip = 0xFFE0557F;
		for (int side = 0; side < 2; side++) {
			int x0 = side == 0 ? 2 : 13;
			int step = side == 0 ? -1 : 1;
			set(out, x0, 4, gill);
			set(out, x0 + step, 3, tip);
			set(out, x0, 7, gill);
			set(out, x0 + step, 7, tip);
			set(out, x0, 10, gill);
			set(out, x0 + step, 11, tip);
		}
		File file = new File(args[0]);
		file.getParentFile().mkdirs();
		ImageIO.write(out, "png", file);
	}

	private static void set(BufferedImage image, int x, int y, int argb) {
		if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) {
			image.setRGB(x, y, argb);
		}
	}

	private static int clamp(double value) {
		return Math.max(0, Math.min(255, (int) Math.round(value)));
	}
}
