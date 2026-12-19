package decorativeaxolotlblocks.client.vehicle;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;

/** A vanilla boat renderer (with water patch) that draws the boat with axolotl parts. */
public class AxolotlBoatRenderer extends BoatRenderer {
	private final AxolotlBoatModel model;

	/** The texture is taken from the layer's id: {@code textures/entity/boat/<variant>_axolotl.png}. */
	public AxolotlBoatRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation layer) {
		super(context, layer);
		this.model = new AxolotlBoatModel(context.bakeLayer(layer));
	}

	@Override
	protected EntityModel<BoatRenderState> model() {
		return model;
	}
}
