package decorativeaxolotlblocks.client.dragon;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;

/**
 * Draws the Axolotl Dragon: the ender dragon's model with an axolotl's head, in axolotl pink.
 * As it dies, the rays that burst from it are the colours of the rainbow.
 */
public class AxolotlDragonRenderer extends EntityRenderer<EnderDragon, EnderDragonRenderState> {
	private static final Identifier TEXTURE = DecorativeAxolotlBlocks.id("textures/entity/axolotl_dragon.png");
	private static final Identifier EYES_TEXTURE = DecorativeAxolotlBlocks.id("textures/entity/axolotl_dragon_eyes.png");
	private static final Identifier EXPLODING = Identifier.withDefaultNamespace("textures/entity/enderdragon/dragon_exploding.png");
	private static final RenderType DYING = RenderTypes.entityCutoutDissolve(TEXTURE, EXPLODING);
	private static final RenderType EYES = RenderTypes.eyes(EYES_TEXTURE);
	private static final float HALF_SQRT_3 = (float) (Math.sqrt(3.0) / 2.0);
	private final EnderDragonModel model;

	public AxolotlDragonRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer) {
		super(context);
		this.shadowRadius = 0.5F;
		this.model = new EnderDragonModel(context.bakeLayer(layer));
	}

	@Override
	public void submit(EnderDragonRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		// As the ender dragon renderer, without the crystal beams.
		poseStack.pushPose();
		float yr = state.getHistoricalPos(7).yRot();
		float tilt = (float) (state.getHistoricalPos(5).y() - state.getHistoricalPos(10).y());
		poseStack.rotateDegrees(Axis.YP, -yr);
		poseStack.rotateDegrees(Axis.XP, tilt * 10.0F);
		poseStack.translate(0.0F, 0.0F, 1.0F);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.translate(0.0F, -1.501F, 0.0F);
		if (state.deathTime > 0.0F) {
			int color = ARGB.white(1.0F - state.deathTime / 200.0F);
			collector.submitModel(this.model, state, poseStack, DYING, state.lightCoords, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
		} else {
			collector.submitModel(this.model, state, poseStack, TEXTURE, state.lightCoords, OverlayTexture.pack(0.0F, state.hasRedOverlay), state.outlineColor);
		}
		collector.submitModel(this.model, state, poseStack, EYES, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		if (state.deathTime > 0.0F) {
			poseStack.pushPose();
			poseStack.translate(0.0F, -1.0F, -2.0F);
			submitRainbowRays(poseStack, state.deathTime / 200.0F, collector);
			poseStack.popPose();
		}
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	private static void submitRainbowRays(PoseStack poseStack, float deathTime, SubmitNodeCollector collector) {
		collector.submitCustomGeometry(poseStack, RenderTypes.dragonRays(), (pose, buffer) -> {
			float overDrive = Math.min(deathTime > 0.8F ? (deathTime - 0.8F) / 0.2F : 0.0F, 1.0F);
			float alpha = 1.0F - overDrive;
			RandomSource random = RandomSource.createThreadLocalInstance(432L);
			Vector3f origin = new Vector3f();
			Vector3f left = new Vector3f();
			Vector3f right = new Vector3f();
			Vector3f bottom = new Vector3f();
			Quaternionf rotation = new Quaternionf();
			int count = Mth.floor((deathTime + deathTime * deathTime) / 2.0F * 60.0F);
			for (int i = 0; i < count; i++) {
				rotation.rotationXYZ(random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI)
					.rotateXYZ(random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI + deathTime * Mth.HALF_PI);
				pose.rotate(rotation);
				float length = random.nextFloat() * 20.0F + 5.0F + overDrive * 10.0F;
				float width = random.nextFloat() * 2.0F + 1.0F + overDrive * 2.0F;
				// Each ray one colour of the rainbow, fading out toward its tip.
				int rgb = Mth.hsvToRgb((i * 0.13F) % 1.0F, 0.9F, 1.0F) & 0xFFFFFF;
				int inner = ARGB.color(Math.round(alpha * 255.0F), rgb);
				int outer = rgb;
				left.set(-HALF_SQRT_3 * width, length, -0.5F * width);
				right.set(HALF_SQRT_3 * width, length, -0.5F * width);
				bottom.set(0.0F, length, width);
				buffer.addVertex(pose, origin).setColor(inner);
				buffer.addVertex(pose, left).setColor(outer);
				buffer.addVertex(pose, right).setColor(outer);
				buffer.addVertex(pose, origin).setColor(inner);
				buffer.addVertex(pose, right).setColor(outer);
				buffer.addVertex(pose, bottom).setColor(outer);
				buffer.addVertex(pose, origin).setColor(inner);
				buffer.addVertex(pose, bottom).setColor(outer);
				buffer.addVertex(pose, left).setColor(outer);
			}
		});
	}

	@Override
	public EnderDragonRenderState createRenderState() {
		return new EnderDragonRenderState();
	}

	@Override
	public void extractRenderState(EnderDragon entity, EnderDragonRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.flapTime = Mth.lerp(partialTicks, entity.oFlapTime, entity.flapTime);
		state.deathTime = entity.dragonDeathTime > 0 ? entity.dragonDeathTime + partialTicks : 0.0F;
		state.hasRedOverlay = entity.hurtTime > 0;
		state.beamOffset = null;
		DragonPhaseInstance phase = entity.getPhaseManager().getCurrentPhase();
		state.isLandingOrTakingOff = phase.getPhase() == EnderDragonPhase.LANDING || phase.getPhase() == EnderDragonPhase.TAKEOFF;
		state.isSitting = phase.isSitting();
		// The model lifts its head near the egg; the Axolotl Dragon has none.
		state.distanceToEgg = Double.MAX_VALUE;
		state.partialTicks = entity.isDeadOrDying() ? 0.0F : partialTicks;
		state.flightHistory.copyFrom(entity.flightHistory);
	}

	@Override
	protected boolean affectedByCulling(EnderDragon entity) {
		return false;
	}
}
