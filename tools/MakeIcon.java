import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

/**
 * Makes the mod's icon from the icon game test's picture (see IconTest): the lime concrete around
 * the block becomes transparent, and the block is cropped, centred and scaled to a square.
 *
 * <pre>java tools/MakeIcon.java build/run/clientGameTest/screenshots/NNNN_axolotl_icon.png \
 *     src/main/resources/assets/decorative_axolotl_blocks/icon.png 256</pre>
 */
public class MakeIcon {
	public static void main(String[] args) throws Exception {
		BufferedImage in = ImageIO.read(new File(args[0]));
		int size = Integer.parseInt(args[2]);
		int w = in.getWidth();
		int h = in.getHeight();
		BufferedImage keyed = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		int minX = w, minY = h, maxX = -1, maxY = -1;
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int rgb = in.getRGB(x, y);
				int r = rgb >> 16 & 0xFF, g = rgb >> 8 & 0xFF, b = rgb & 0xFF;
				// The concrete is green in every shade; nothing on a pink axolotl is.
				boolean background = g > r + 15 && g > b + 15;
				if (!background) {
					keyed.setRGB(x, y, 0xFF000000 | rgb);
				}
			}
		}
		// Clear specks: groups of fewer than 64 pixels that touch nothing else.
		boolean[] seen = new boolean[w * h];
		for (int start = 0; start < w * h; start++) {
			if (seen[start] || keyed.getRGB(start % w, start / w) == 0) {
				continue;
			}
			java.util.List<Integer> group = new java.util.ArrayList<>();
			java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>(java.util.List.of(start));
			seen[start] = true;
			while (!queue.isEmpty()) {
				int i = queue.poll();
				group.add(i);
				int x = i % w, y = i / w;
				int[][] near = {{x + 1, y}, {x - 1, y}, {x, y + 1}, {x, y - 1}};
				for (int[] n : near) {
					if (n[0] >= 0 && n[0] < w && n[1] >= 0 && n[1] < h && !seen[n[1] * w + n[0]] && keyed.getRGB(n[0], n[1]) != 0) {
						seen[n[1] * w + n[0]] = true;
						queue.add(n[1] * w + n[0]);
					}
				}
			}
			for (int i : group) {
				if (group.size() < 64) {
					keyed.setRGB(i % w, i / w, 0);
				} else {
					minX = Math.min(minX, i % w);
					minY = Math.min(minY, i / w);
					maxX = Math.max(maxX, i % w);
					maxY = Math.max(maxY, i / w);
				}
			}
		}
		int side = Math.max(maxX - minX + 1, maxY - minY + 1);
		int pad = side / 16;
		int full = side + 2 * pad;
		BufferedImage square = new BufferedImage(full, full, BufferedImage.TYPE_INT_ARGB);
		int ox = pad + (side - (maxX - minX + 1)) / 2;
		int oy = pad + (side - (maxY - minY + 1)) / 2;
		square.getGraphics().drawImage(keyed.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1), ox, oy, null);
		BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		var g = out.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.drawImage(square, 0, 0, size, size, null);
		g.dispose();
		ImageIO.write(out, "png", new File(args[1]));
	}
}
