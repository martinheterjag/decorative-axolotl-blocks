import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/**
 * Draws the axolotl portal's animated texture: a golden swirl turning around the middle, 32 frames
 * of 16x16 stacked vertically. Our own drawing, in the spirit of the nether portal.
 *
 * <pre>java tools/MakePortalTexture.java src/main/resources/assets/decorative_axolotl_blocks/textures/block/axolotl_portal.png</pre>
 */
public class MakePortalTexture {
	private static final int SIZE = 16;
	private static final int FRAMES = 32;

	public static void main(String[] args) throws Exception {
		BufferedImage out = new BufferedImage(SIZE, SIZE * FRAMES, BufferedImage.TYPE_INT_ARGB);
		for (int frame = 0; frame < FRAMES; frame++) {
			double turn = 2 * Math.PI * frame / FRAMES;
			for (int y = 0; y < SIZE; y++) {
				for (int x = 0; x < SIZE; x++) {
					// Two swirls, wrapping around the tile edges so neighbouring blocks join up.
					double v = 0;
					for (int k = 0; k < 2; k++) {
						double cx = k == 0 ? 8 : 0;
						double cy = k == 0 ? 8 : 0;
						double dx = wrap(x + 0.5 - cx);
						double dy = wrap(y + 0.5 - cy);
						double r = Math.sqrt(dx * dx + dy * dy);
						double a = Math.atan2(dy, dx);
						v += Math.sin(3 * a + r * 0.9 - turn * (k == 0 ? 1 : -1));
					}
					v += 0.6 * Math.sin((x + y) * 0.8 + 2 * turn);
					double t = (v + 2.6) / 5.2; // 0..1
					t = Math.max(0, Math.min(1, t));
					int r = (int) (150 + 105 * t);
					int g = (int) (90 + 140 * t);
					int b = (int) (10 + 70 * t * t);
					int alpha = (int) (150 + 70 * t);
					out.setRGB(x, frame * SIZE + y, alpha << 24 | r << 16 | g << 8 | b);
				}
			}
		}
		ImageIO.write(out, "png", new File(args[0]));
	}

	private static double wrap(double d) {
		while (d > SIZE / 2.0) {
			d -= SIZE;
		}
		while (d < -SIZE / 2.0) {
			d += SIZE;
		}
		return d;
	}
}
