package decorativeaxolotlblocks.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.client.vehicle.AxolotlMinecartRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractMinecartRenderer;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Axolotl minecarts are drawn with their own model and texture (see {@link AxolotlMinecartRenderer}).
 * Other minecarts are drawn as usual.
 */
@Mixin(AbstractMinecartRenderer.class)
abstract class AbstractMinecartRendererMixin {
	@WrapOperation(method = "submit", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/resources/Identifier;III)V"))
	private void decorativeAxolotlBlocks$axolotlModel(SubmitNodeCollector collector, Model<Object> model, Object state, PoseStack poseStack,
			Identifier texture, int light, int overlay, int outline, Operation<Void> original) {
		if ((Object) this instanceof AxolotlMinecartRenderer renderer) {
			collector.submitModel(renderer.model(), (MinecartRenderState) state, poseStack, renderer.model().renderType(renderer.texture()), light,
				overlay, outline);
		} else {
			original.call(collector, model, state, poseStack, texture, light, overlay, outline);
		}
	}
}
