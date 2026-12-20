package decorativeaxolotlblocks.client.clothing;

import java.io.IOException;
import java.io.InputStream;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/** A texture drawn in code from other textures whenever resources load, so it follows resource packs. */
public class GeneratedTexture extends ReloadableTexture {
	@FunctionalInterface
	public interface Painter {
		NativeImage paint(ResourceManager resources) throws IOException;
	}

	private final Painter painter;

	public GeneratedTexture(final Identifier id, final Painter painter) {
		super(id);
		this.painter = painter;
	}

	@Override
	public TextureContents loadContents(final ResourceManager resources) throws IOException {
		return new TextureContents(painter.paint(resources), null);
	}

	public static NativeImage read(ResourceManager resources, Identifier id) throws IOException {
		try (InputStream in = resources.getResourceOrThrow(id).open()) {
			return NativeImage.read(in);
		}
	}

	/**
	 * Stretches a w x h area at (u, v) of a texture, in 64-wide texture pixels scaled by {@code scale},
	 * over a dw x dh area at (du, dv) of another, optionally mirrored left to right.
	 */
	public static void stretch(NativeImage from, int scale, int u, int v, int w, int h, NativeImage to, int du, int dv, int dw, int dh, boolean mirror) {
		for (int y = 0; y < dh; y++) {
			for (int x = 0; x < dw; x++) {
				int sx = (mirror ? dw - 1 - x : x) * w * scale / dw;
				int sy = y * h * scale / dh;
				to.setPixel(du + x, dv + y, from.getPixel(u * scale + sx, v * scale + sy));
			}
		}
	}
}
