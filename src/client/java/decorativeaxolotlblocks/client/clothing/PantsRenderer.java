package decorativeaxolotlblocks.client.clothing;

import decorativeaxolotlblocks.client.FlatFaces;
import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Axolotl pants: the pants themselves are drawn the vanilla way, from their equipment asset; then an
 * axolotl tail, fixed to the wearer's body at the back of the waist, that sways as they walk.
 */
public class PantsRenderer implements ArmorRenderer {
	private final HumanoidModel<HumanoidRenderState> pants;
	private final TailModel tail;
	private final EquipmentLayerRenderer equipment;
	private final Identifier tailTexture;

	public PantsRenderer(final EntityRendererProvider.Context context, final Identifier tailTexture) {
		this.pants = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_ARMOR.legs()));
		this.tail = new TailModel(FlatFaces.showFrontFromBehind(context.bakeLayer(ClothingModels.TAIL_LAYER)));
		this.equipment = context.getEquipmentRenderer();
		this.tailTexture = tailTexture;
	}

	@Override
	public void render(final PoseStack poseStack, final SubmitNodeCollector collector, final ItemStack stack, final HumanoidRenderState state,
			final EquipmentSlot slot, final int light, final HumanoidModel<HumanoidRenderState> contextModel) {
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		if (equippable != null && equippable.assetId().isPresent()) {
			equipment.renderLayers(EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS, equippable.assetId().get(), pants, state, stack, poseStack, collector,
				light, state.outlineColor);
		}
		// Back faces are culled so the flat tail doesn't flicker; its texture has both sides.
		collector.submitModel(tail, state, poseStack, RenderTypes.entityCutoutCull(tailTexture), light, OverlayTexture.NO_OVERLAY, state.outlineColor);
	}

	/** A humanoid model with nothing but the tail, so the tail follows the wearer's body. */
	static class TailModel extends HumanoidModel<HumanoidRenderState> {
		private final ModelPart tail;

		TailModel(final ModelPart root) {
			super(root);
			this.tail = root.getChild("body").getChild("tail");
		}

		@Override
		public void setupAnim(final HumanoidRenderState state) {
			super.setupAnim(state);
			// Sways from side to side as the wearer walks, and a little while they stand.
			float walk = Mth.sin(state.walkAnimationPos * 0.6662F) * 0.4F * state.walkAnimationSpeed;
			float idle = Mth.sin(state.ageInTicks * 0.08F) * 0.08F;
			this.tail.yRot = walk + idle;
		}
	}
}
