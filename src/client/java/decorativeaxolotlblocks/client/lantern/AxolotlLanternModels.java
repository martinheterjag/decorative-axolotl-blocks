package decorativeaxolotlblocks.client.lantern;

import decorativeaxolotlblocks.client.FlatFaces;
import java.util.Locale;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.client.StuffedAxolotlModels;
import decorativeaxolotlblocks.client.clothing.GeneratedTexture;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/** Shared drawing of the sitting, glowing axolotl, for the block and for its item. */
public final class AxolotlLanternModels {
	/** About as big as a lantern. */
	private static final float ADULT_SCALE = 0.6F;
	private static final float BABY_SCALE = 0.75F;
	/** Warm lantern light and blue soul fire light. */
	private static final int LANTERN_GLOW = 0xFFFFB860;
	private static final int SOUL_GLOW = 0xFF60E8FF;

	private AxolotlLanternModels() {
	}

	public static EntityModel<AxolotlRenderState> bake(EntityModelSet models, boolean baby, boolean hanging) {
		return new SittingAxolotlModel(FlatFaces.showFrontFromBehind(models.bakeLayer(baby ? ModelLayers.AXOLOTL_BABY : ModelLayers.AXOLOTL)), baby,
			hanging ? SittingAxolotlModel.Pose.HANGING : SittingAxolotlModel.Pose.SITTING);
	}

	/** Places the model in the block, sitting on its floor (or 1 pixel up when hanging, like a lantern), looking towards {@code facing}. */
	public static void applyTransform(PoseStack poseStack, Direction facing, boolean baby, boolean hanging) {
		float scale = baby ? BABY_SCALE : ADULT_SCALE;
		poseStack.translate(0.5F, hanging ? 1.0F / 16.0F : 0.0F, 0.5F);
		poseStack.rotate(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
		poseStack.scale(scale, scale, scale);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, EntityModel.MODEL_Y_OFFSET, 0.0F);
	}

	/**
	 * Draws the axolotl, then the same model again in its glow texture, unaffected by light and blended
	 * over it: the glow seems to come from inside it. Back faces are culled: the tail and fins are flat
	 * boxes whose two sides lie in the same plane and would flicker (z-fighting).
	 */
	public static void submit(SubmitNodeCollector collector, PoseStack poseStack, EntityModel<AxolotlRenderState> model, Axolotl.Variant variant,
			boolean baby, boolean soul, int light, int outlineColor) {
		AxolotlRenderState state = StuffedAxolotlModels.pose(variant, baby);
		collector.submitModel(model, state, poseStack, RenderTypes.entityCutoutCull(StuffedAxolotlModels.texture(variant, baby)), light,
			OverlayTexture.NO_OVERLAY, outlineColor);
		collector.submitModel(model, state, poseStack, RenderTypes.eyes(glowTexture(variant, baby, soul)), light,
			OverlayTexture.NO_OVERLAY, 0);
	}

	public static Identifier glowTexture(Axolotl.Variant variant, boolean baby, boolean soul) {
		return DecorativeAxolotlBlocks.id(String.format(Locale.ROOT, "textures/entity/lantern/%s%s_%sglow.png",
			variant.getSerializedName(), baby ? "_baby" : "", soul ? "soul_" : ""));
	}

	/**
	 * The glow: the axolotl's skin lit up in the light's colour (a screen blend), laid over the skin
	 * faintly on its body and strongly where it is thin (gills, legs, fins and tail), as if light
	 * inside it shone through the skin.
	 */
	public static NativeImage paintGlow(ResourceManager resources, Axolotl.Variant variant, boolean baby, boolean soul) throws java.io.IOException {
		try (NativeImage axolotl = GeneratedTexture.read(resources, StuffedAxolotlModels.texture(variant, baby))) {
			int size = baby ? 32 : 64;
			int a = Math.max(1, axolotl.getWidth() / size);
			int colour = soul ? SOUL_GLOW : LANTERN_GLOW;
			NativeImage out = new NativeImage(axolotl.getWidth(), axolotl.getHeight(), true);
			for (int y = 0; y < axolotl.getHeight(); y++) {
				for (int x = 0; x < axolotl.getWidth(); x++) {
					int pixel = axolotl.getPixel(x, y);
					if (ARGB.alpha(pixel) == 0) {
						out.setPixel(x, y, 0);
						continue;
					}
					float strength = isThin(x / a, y / a, baby) ? 0.8F : 0.45F;
					out.setPixel(x, y, ARGB.color((int) (255 * strength), screen(pixel, colour)));
				}
			}
			return out;
		}
	}

	private static int screen(int a, int b) {
		return ARGB.color(255,
			255 - (255 - ARGB.red(a)) * (255 - ARGB.red(b)) / 255,
			255 - (255 - ARGB.green(a)) * (255 - ARGB.green(b)) / 255,
			255 - (255 - ARGB.blue(a)) * (255 - ARGB.blue(b)) / 255);
	}

	/** The thin parts of the axolotl texture: gills, legs, the fin along the back and the tail. */
	private static boolean isThin(int u, int v, boolean baby) {
		if (baby) {
			return u >= 20 && v < 18          // gills and legs
				|| u >= 10 && u < 28 && v >= 9 && v < 20 && !(u < 20 && v < 12) // tail
				|| u < 10 && v >= 12;         // body fin
		}
		return v >= 37                       // gills
			|| v >= 13 && v < 18 && u < 8     // legs
			|| v >= 17 && v < 36 && u >= 2 && u < 30 && !(v < 21 && u < 28 && u >= 8); // body fin and tail
	}
}
