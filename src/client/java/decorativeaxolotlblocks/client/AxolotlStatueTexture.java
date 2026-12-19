package decorativeaxolotlblocks.client;

import java.io.IOException;
import java.io.InputStream;

import com.mojang.blaze3d.platform.NativeImage;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * A texture that makes a model look like it is made of a vanilla block (gold, iron, copper, diamond...).
 *
 * <p>The axolotl model is mapped onto a 64x64 texture, while a block texture is 16x16, so the block
 * texture is tiled 4x4 times. It is built from whatever block texture is loaded, so it follows
 * resource packs, and it is rebuilt when resources reload.
 */
public class AxolotlStatueTexture extends ReloadableTexture {
	private static final int TILES = 4;

	private final String block;

	/** @param block vanilla block id path, e.g. {@code gold_block} */
	public AxolotlStatueTexture(final String block) {
		super(id(block));
		this.block = block;
	}

	public static Identifier id(final String block) {
		return DecorativeAxolotlBlocks.id("textures/entity/statue/" + block + ".png");
	}

	@Override
	public TextureContents loadContents(final ResourceManager resourceManager) throws IOException {
		try (InputStream in = resourceManager.getResourceOrThrow(Identifier.withDefaultNamespace("textures/block/" + block + ".png")).open();
				NativeImage source = NativeImage.read(in)) {
			// Animated textures stack frames vertically; use the first square frame.
			int size = source.getWidth();
			NativeImage tiled = new NativeImage(size * TILES, size * TILES, false);
			for (int y = 0; y < size * TILES; y++) {
				for (int x = 0; x < size * TILES; x++) {
					tiled.setPixel(x, y, source.getPixel(x % size, y % size));
				}
			}
			return new TextureContents(tiled, null);
		}
	}
}
