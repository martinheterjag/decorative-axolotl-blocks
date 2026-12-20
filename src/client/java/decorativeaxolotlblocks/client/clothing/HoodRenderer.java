package decorativeaxolotlblocks.client.clothing;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Draws the axolotl hood. As a humanoid model it is posed with the wearer's head, like vanilla armour. */
public class HoodRenderer implements ArmorRenderer {
	private final HumanoidModel<HumanoidRenderState> model;
	private final Identifier texture;

	public HoodRenderer(final HumanoidModel<HumanoidRenderState> model, final Identifier texture) {
		this.model = model;
		this.texture = texture;
	}

	@Override
	public void render(final PoseStack poseStack, final SubmitNodeCollector collector, final ItemStack stack, final HumanoidRenderState state,
			final EquipmentSlot slot, final int light, final HumanoidModel<HumanoidRenderState> contextModel) {
		// Back faces are culled so the flat gills don't flicker; their texture has both sides.
		collector.submitModel(model, state, poseStack, RenderTypes.entityCutoutCull(texture), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
	}
}
