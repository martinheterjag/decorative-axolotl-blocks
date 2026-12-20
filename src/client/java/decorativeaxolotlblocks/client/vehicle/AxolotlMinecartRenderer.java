package decorativeaxolotlblocks.client.vehicle;

import decorativeaxolotlblocks.vehicle.AxolotlMinecart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;

/**
 * A vanilla minecart renderer for axolotl minecarts. The vanilla renderer always uses the vanilla
 * minecart model and texture; {@code AbstractMinecartRendererMixin} swaps in {@link #model()} and
 * {@link #texture()}.
 *
 * <p>Vanilla turns the minecart along the rail it is on, not the way it is going. This renderer works
 * out which way vanilla will turn it and, if that would make the axolotl look backwards, tells the
 * model to turn the axolotl around, so it always looks along the minecart's heading.
 */
public class AxolotlMinecartRenderer extends MinecartRenderer {
	private final AxolotlMinecartModel model;
	private final Identifier texture;

	public AxolotlMinecartRenderer(final EntityRendererProvider.Context context, final ModelLayerLocation layer, final Identifier texture) {
		super(context, layer);
		this.model = new AxolotlMinecartModel(context.bakeLayer(layer));
		this.texture = texture;
	}

	public AxolotlMinecartModel model() {
		return model;
	}

	public Identifier texture() {
		return texture;
	}

	@Override
	public MinecartRenderState createRenderState() {
		return new AxolotlMinecartRenderState();
	}

	@Override
	public void extractRenderState(final AbstractMinecart entity, final MinecartRenderState state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		if (state instanceof AxolotlMinecartRenderState axolotlState && entity instanceof AxolotlMinecart minecart) {
			float heading = minecart.heading();
			if (Float.isNaN(heading)) {
				axolotlState.turnedAround = false;
				return;
			}
			// The model's head points to -x. After the renderer's flip (scale -1, -1, 1) and its turn of
			// `yaw` degrees around y, that is the world direction (cos yaw, -sin yaw).
			float yaw = vanillaYaw(state) * Mth.DEG_TO_RAD;
			double dot = Mth.cos(yaw) * Mth.cos(heading) - Mth.sin(yaw) * Mth.sin(heading);
			axolotlState.turnedAround = dot < 0.0;
		}
	}

	/** The turn around y, in degrees, that {@code AbstractMinecartRenderer.submit} gives the minecart. */
	private static float vanillaYaw(final MinecartRenderState state) {
		if (state.isNewRender) {
			return state.yRot;
		}
		float rotation = state.yRot;
		if (state.posOnRail != null && state.frontPos != null && state.backPos != null) {
			Vec3 direction = state.backPos.subtract(state.frontPos);
			if (direction.length() != 0.0) {
				direction = direction.normalize();
				rotation = (float) (Math.atan2(direction.z, direction.x) * 180.0 / Math.PI);
			}
		}
		return 180.0F - rotation;
	}
}
