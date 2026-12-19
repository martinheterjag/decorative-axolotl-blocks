package decorativeaxolotlblocks.client.vehicle;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.resources.Identifier;

/**
 * A vanilla minecart renderer with the axolotl minecart model. The vanilla renderer always uses the
 * vanilla minecart texture; {@code AbstractMinecartRendererMixin} swaps in {@link #texture()}.
 */
public class AxolotlMinecartRenderer extends MinecartRenderer {
	private final Identifier texture;

	public AxolotlMinecartRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation layer, final Identifier texture) {
		super(context, layer);
		this.texture = texture;
	}

	public Identifier texture() {
		return texture;
	}
}
