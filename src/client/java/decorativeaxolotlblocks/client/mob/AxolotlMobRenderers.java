package decorativeaxolotlblocks.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;

import decorativeaxolotlblocks.client.mob.AxolotlPartLayer.Placement;
import decorativeaxolotlblocks.mobs.AxolotlCow;
import decorativeaxolotlblocks.mobs.AxolotlHorse;
import decorativeaxolotlblocks.mobs.AxolotlSheep;
import decorativeaxolotlblocks.mobs.AxolotlTurtle;
import decorativeaxolotlblocks.mobs.AxolotlVillager;
import decorativeaxolotlblocks.mobs.Enderlotl;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.animal.equine.BabyHorseModel;
import net.minecraft.client.model.animal.equine.EquineSaddleModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.animal.sheep.BabySheepModel;
import net.minecraft.client.model.animal.sheep.SheepFurModel;
import net.minecraft.client.model.animal.sheep.SheepModel;
import net.minecraft.client.model.animal.turtle.AdultTurtleModel;
import net.minecraft.client.model.animal.turtle.BabyTurtleModel;
import net.minecraft.client.model.animal.turtle.TurtleModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.model.npc.BabyVillagerModel;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CarriedBlockLayer;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.HorseRenderState;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.client.renderer.entity.state.TurtleRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Renderers of the axolotl mobs: the vanilla mobs' models with their heads hidden and an axolotl's
 * head drawn in their place by {@link AxolotlPartLayer}, over body textures from {@link MobTextures}.
 */
public final class AxolotlMobRenderers {
	private AxolotlMobRenderers() {
	}

	public static final class Cow extends AgeableMobRenderer<AxolotlCow, CowRenderState, CowModel> {
		public Cow(final EntityRendererProvider.Context context) {
			super(context, AxolotlPartLayer.hide(new CowModel(context.bakeLayer(ModelLayers.COW)), "head"),
				AxolotlPartLayer.hide(new CowModel(context.bakeLayer(ModelLayers.COW_BABY)), "head"), 0.7F);
			this.addLayer(AxolotlPartLayer.head(this, context.getModelSet(), state -> Axolotl.Variant.GOLD,
				Placement.of(0.0F, 0.0F, -3.5F, 1.4F, "head"), Placement.of(0.0F, -1.5F, -2.5F, 1.0F, "head")));
		}

		@Override
		public Identifier getTextureLocation(final CowRenderState state) {
			return MobTextures.COW.id(state.isBaby);
		}

		@Override
		public CowRenderState createRenderState() {
			return new CowRenderState();
		}
	}

	public static final class Horse extends AbstractHorseRenderer<AxolotlHorse, HorseRenderState, HorseModel> {
		public Horse(final EntityRendererProvider.Context context) {
			super(context, hideHorseHead(new HorseModel(context.bakeLayer(ModelLayers.HORSE))),
				hideHorseHead(new BabyHorseModel(context.bakeLayer(ModelLayers.HORSE_BABY))));
			EntityModelSet models = context.getModelSet();
			this.addLayer(AxolotlPartLayer.head(this, models, state -> Axolotl.Variant.CYAN,
				// No neck: the head sits at the front of the body like an axolotl's, held level against the
				// neck's tilt (30 degrees on the horse, 35 on the foal) but still turning and nodding with it.
				Placement.of(0.0F, -1.1F, -4.0F, 1.5F, "head_parts").tilted(-30.0F),
				Placement.of(0.0F, -1.7F, -2.5F, 1.05F, "head_parts").tilted(-35.0F)));
			this.addLayer(new SimpleEquipmentLayer<>(this, context.getEquipmentRenderer(), EquipmentClientInfo.LayerType.HORSE_BODY, state -> state.bodyArmorItem,
				hideHorseHead(new HorseModel(context.bakeLayer(ModelLayers.HORSE_ARMOR))), null, 2));
			EquineSaddleModel saddle = new EquineSaddleModel(context.bakeLayer(ModelLayers.HORSE_SADDLE));
			AxolotlPartLayer.hide(saddle, "head_parts");
			this.addLayer(new SimpleEquipmentLayer<>(this, context.getEquipmentRenderer(), EquipmentClientInfo.LayerType.HORSE_SADDLE, state -> state.saddle,
				saddle, null, 2));
		}

		/** Hides the neck with the mane and the head on it. */
		private static <T extends HorseModel> T hideHorseHead(T model) {
			return AxolotlPartLayer.hide(model, "head_parts");
		}

		@Override
		public Identifier getTextureLocation(final HorseRenderState state) {
			return MobTextures.HORSE.id(state.isBaby);
		}

		@Override
		public HorseRenderState createRenderState() {
			return new HorseRenderState();
		}

		@Override
		public void extractRenderState(final AxolotlHorse entity, final HorseRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.variant = entity.getVariant();
			state.markings = entity.getMarkings();
			state.bodyArmorItem = entity.getBodyArmorItem().copy();
		}
	}

	public static final class Sheep extends AgeableMobRenderer<AxolotlSheep, SheepRenderState, SheepModel> {
		private static final Identifier BODY = Identifier.withDefaultNamespace("textures/entity/sheep/sheep.png");
		private static final Identifier BABY_BODY = Identifier.withDefaultNamespace("textures/entity/sheep/sheep_baby.png");

		public Sheep(final EntityRendererProvider.Context context) {
			super(context, AxolotlPartLayer.hide(new SheepModel(context.bakeLayer(ModelLayers.SHEEP)), "head"),
				AxolotlPartLayer.hide(new BabySheepModel(context.bakeLayer(ModelLayers.SHEEP_BABY)), "head"), 0.7F);
			this.addLayer(new Wool(this, context.getModelSet()));
			this.addLayer(AxolotlPartLayer.head(this, context.getModelSet(), state -> Axolotl.Variant.BLUE,
				Placement.of(0.0F, -1.0F, -2.5F, 1.2F, "head"), Placement.of(0.0F, -2.0F, -1.5F, 0.9F, "head")));
		}

		@Override
		public Identifier getTextureLocation(final SheepRenderState state) {
			return state.isBaby ? BABY_BODY : BODY;
		}

		@Override
		public SheepRenderState createRenderState() {
			return new SheepRenderState();
		}

		@Override
		public void extractRenderState(final AxolotlSheep entity, final SheepRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.headEatAngleScale = entity.getHeadEatAngleScale(partialTicks);
			state.headEatPositionScale = entity.getHeadEatPositionScale(partialTicks);
			state.isSheared = entity.isSheared();
			state.woolColor = entity.getColor();
			state.isJebSheep = checkMagicName(entity, "jeb_");
		}
	}

	/** The vanilla sheep's wool and undercoat, without the wool on its head. */
	private static final class Wool extends RenderLayer<SheepRenderState, SheepModel> {
		private static final Identifier WOOL = Identifier.withDefaultNamespace("textures/entity/sheep/sheep_wool.png");
		private static final Identifier BABY_WOOL = Identifier.withDefaultNamespace("textures/entity/sheep/sheep_wool_baby.png");
		private static final Identifier UNDERCOAT = Identifier.withDefaultNamespace("textures/entity/sheep/sheep_wool_undercoat.png");
		private final EntityModel<SheepRenderState> adult;
		private final EntityModel<SheepRenderState> baby;
		private final EntityModel<SheepRenderState> undercoat;

		Wool(final RenderLayerParent<SheepRenderState, SheepModel> parent, final EntityModelSet models) {
			super(parent);
			this.adult = AxolotlPartLayer.hide(new SheepFurModel(models.bakeLayer(ModelLayers.SHEEP_WOOL)), "head");
			this.baby = AxolotlPartLayer.hide(new SheepFurModel(models.bakeLayer(ModelLayers.SHEEP_BABY_WOOL)), "head");
			this.undercoat = AxolotlPartLayer.hide(new SheepFurModel(models.bakeLayer(ModelLayers.SHEEP_WOOL_UNDERCOAT)), "head");
		}

		@Override
		public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int light, final SheepRenderState state, final float yRot,
				final float xRot) {
			if (state.isInvisible) {
				return;
			}
			if (!state.isBaby && (state.isJebSheep || state.woolColor != DyeColor.WHITE)) {
				coloredCutoutModelCopyLayerRender(undercoat, UNDERCOAT, poseStack, collector, light, state, state.getWoolColor(), 1);
			}
			if (!state.isSheared) {
				coloredCutoutModelCopyLayerRender(state.isBaby ? baby : adult, state.isBaby ? BABY_WOOL : WOOL, poseStack, collector, light, state,
					state.getWoolColor(), state.isBaby ? 1 : 0);
			}
		}
	}

	public static final class Turtle extends AgeableMobRenderer<AxolotlTurtle, TurtleRenderState, TurtleModel> {
		public Turtle(final EntityRendererProvider.Context context) {
			super(context, AxolotlPartLayer.hide(new AdultTurtleModel(context.bakeLayer(ModelLayers.TURTLE)), "head"),
				AxolotlPartLayer.hide(new BabyTurtleModel(context.bakeLayer(ModelLayers.TURTLE_BABY)), "head"), 0.7F);
			this.addLayer(AxolotlPartLayer.head(this, context.getModelSet(), state -> Axolotl.Variant.WILD,
				Placement.of(0.0F, 1.0F, -1.0F, 1.0F, "head"), Placement.of(0.0F, -0.5F, -1.5F, 0.5F, "head")));
		}

		@Override
		protected float getShadowRadius(final TurtleRenderState state) {
			float radius = super.getShadowRadius(state);
			return state.isBaby ? radius * 0.83F : radius;
		}

		@Override
		public Identifier getTextureLocation(final TurtleRenderState state) {
			return MobTextures.TURTLE.id(state.isBaby);
		}

		@Override
		public TurtleRenderState createRenderState() {
			return new TurtleRenderState();
		}

		@Override
		public void extractRenderState(final AxolotlTurtle entity, final TurtleRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.isOnLand = !entity.isInWater() && entity.onGround();
			state.isLayingEgg = entity.isLayingEgg();
			state.hasEgg = !entity.isBaby() && entity.hasEgg();
		}
	}

	public static final class Enderlotl extends MobRenderer<decorativeaxolotlblocks.mobs.Enderlotl, EndermanRenderState, EndermanModel<EndermanRenderState>> {
		private final net.minecraft.client.renderer.block.BlockModelResolver blockModelResolver;

		public Enderlotl(final EntityRendererProvider.Context context) {
			super(context, AxolotlPartLayer.hide(new EndermanModel<>(context.bakeLayer(ModelLayers.ENDERMAN)), "head"), 0.5F);
			this.blockModelResolver = context.getBlockModelResolver();
			this.addLayer(AxolotlPartLayer.head(this, context.getModelSet(), state -> Axolotl.Variant.LUCY,
				Placement.of(0.0F, -3.5F, -0.5F, 1.4F, "head"), Placement.of(0.0F, -3.5F, -0.5F, 1.4F, "head")));
			this.addLayer(new CarriedBlockLayer(this));
		}

		@Override
		public Identifier getTextureLocation(final EndermanRenderState state) {
			return MobTextures.ENDERLOTL.id(false);
		}

		@Override
		public EndermanRenderState createRenderState() {
			return new EndermanRenderState();
		}

		@Override
		public net.minecraft.world.phys.Vec3 getRenderOffset(final EndermanRenderState state) {
			net.minecraft.world.phys.Vec3 offset = super.getRenderOffset(state);
			if (state.isCreepy) {
				double d = 0.02 * state.scale;
				return offset.add(this.random().nextGaussian() * d, 0.0, this.random().nextGaussian() * d);
			}
			return offset;
		}

		private java.util.Random random() {
			return java.util.concurrent.ThreadLocalRandom.current();
		}

		@Override
		public void extractRenderState(final decorativeaxolotlblocks.mobs.Enderlotl entity, final EndermanRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			HumanoidMobRenderer.extractHumanoidRenderState(entity, state, partialTicks, this.itemModelResolver);
			state.isCreepy = entity.isCreepy();
			BlockState carried = entity.getCarriedBlock();
			if (carried != null) {
				this.blockModelResolver.update(state.carriedBlock, carried, EndermanRenderer.BLOCK_DISPLAY_CONTEXT);
			} else {
				state.carriedBlock.clear();
			}
		}
	}

	public static final class Villager extends AgeableMobRenderer<AxolotlVillager, VillagerRenderState, VillagerModel> {
		/**
		 * The head colour of each villager being drawn, by render state: vanilla's villager layers need
		 * the vanilla render state type, so the colour cannot be a field of a state of our own.
		 */
		private final java.util.Map<VillagerRenderState, Axolotl.Variant> variants = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
		private static final Identifier BODY = Identifier.withDefaultNamespace("textures/entity/villager/villager.png");
		private static final Identifier BABY_BODY = Identifier.withDefaultNamespace("textures/entity/villager/villager_baby.png");

		public Villager(final EntityRendererProvider.Context context) {
			super(context, AxolotlPartLayer.hide(new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER)), "head"),
				AxolotlPartLayer.hide(new BabyVillagerModel(context.bakeLayer(ModelLayers.VILLAGER_BABY)), "head"), 0.5F);
			EntityModelSet models = context.getModelSet();
			this.addLayer(new VillagerProfessionLayer<>(this, context.getResourceManager(), "villager",
				AxolotlPartLayer.hide(new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER_NO_HAT)), "head"),
				AxolotlPartLayer.hide(new BabyVillagerModel(context.bakeLayer(ModelLayers.VILLAGER_BABY_NO_HAT)), "head")));
			this.addLayer(AxolotlPartLayer.head(this, models, state -> variants.getOrDefault(state, Axolotl.Variant.LUCY),
				Placement.of(0.0F, -3.5F, -0.5F, 1.4F, "head"), Placement.of(0.0F, -3.0F, -0.5F, 1.2F, "head")));
			this.addLayer(AxolotlPartLayer.tail(this, models, state -> variants.getOrDefault(state, Axolotl.Variant.LUCY),
				Placement.of(0.0F, 10.0F, 3.0F, 1.0F, "body").tilted(-25.0F), Placement.of(0.0F, 4.0F, 2.0F, 0.6F, "body").tilted(-25.0F)));
			this.addLayer(new CrossedArmsItemLayer<>(this));
		}

		@Override
		public Identifier getTextureLocation(final VillagerRenderState state) {
			return state.isBaby ? BABY_BODY : BODY;
		}

		@Override
		protected float getShadowRadius(final VillagerRenderState state) {
			float radius = super.getShadowRadius(state);
			return state.isBaby ? radius * 0.5F : radius;
		}

		@Override
		public VillagerRenderState createRenderState() {
			return new VillagerRenderState();
		}

		@Override
		public void extractRenderState(final AxolotlVillager entity, final VillagerRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			HoldingEntityRenderState.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
			state.isUnhappy = entity.getUnhappyCounter() > 0;
			state.villagerData = entity.getVillagerData();
			variants.put(state, entity.headVariant());
		}
	}
}
