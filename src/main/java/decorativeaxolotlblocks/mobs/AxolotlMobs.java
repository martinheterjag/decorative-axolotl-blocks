package decorativeaxolotlblocks.mobs;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import decorativeaxolotlblocks.block.AxolotlHeadBlock;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The Axolotl Dimension's mobs: vanilla mobs with axolotl heads, each its own entity type so it can
 * look different and spawn on the dimension's head block ground. Also the axolotl pearl, dropped by
 * enderlotls and thrown like an ender pearl.
 */
public final class AxolotlMobs {
	public static EntityType<AxolotlCow> COW;
	public static EntityType<AxolotlHorse> HORSE;
	public static EntityType<AxolotlSheep> SHEEP;
	public static EntityType<AxolotlTurtle> TURTLE;
	public static EntityType<Enderlotl> ENDERLOTL;
	public static EntityType<AxolotlVillager> VILLAGER;
	public static Item AXOLOTL_PEARL;

	private AxolotlMobs() {
	}

	public static void register() {
		// The vanilla mobs' sizes.
		COW = register("axolotl_cow", EntityType.Builder.of(AxolotlCow::new, MobCategory.CREATURE)
			.sized(0.9F, 1.4F).eyeHeight(1.3F).passengerAttachments(1.36875F).clientTrackingRange(10));
		HORSE = register("axolotl_horse", EntityType.Builder.of(AxolotlHorse::new, MobCategory.CREATURE)
			.sized(1.3964844F, 1.6F).eyeHeight(1.52F).passengerAttachments(1.44375F).clientTrackingRange(10));
		SHEEP = register("axolotl_sheep", EntityType.Builder.of(AxolotlSheep::new, MobCategory.CREATURE)
			.sized(0.9F, 1.3F).eyeHeight(1.235F).passengerAttachments(1.2375F).clientTrackingRange(10));
		TURTLE = register("axolotl_turtle", EntityType.Builder.of(AxolotlTurtle::new, MobCategory.CREATURE)
			.sized(1.2F, 0.4F).passengerAttachments(new net.minecraft.world.phys.Vec3(0.0, 0.55625, -0.25)).clientTrackingRange(10));
		ENDERLOTL = register("enderlotl", EntityType.Builder.of(Enderlotl::new, MobCategory.MONSTER)
			.sized(0.6F, 2.9F).eyeHeight(2.55F).passengerAttachments(2.80625F).clientTrackingRange(8).notInPeaceful());
		VILLAGER = register("axolotl_villager", EntityType.Builder.of(AxolotlVillager::new, MobCategory.MISC)
			.sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));

		FabricDefaultAttributeRegistry.register(COW, AbstractCow.createAttributes());
		FabricDefaultAttributeRegistry.register(HORSE, AbstractHorse.createBaseHorseAttributes());
		FabricDefaultAttributeRegistry.register(SHEEP, Sheep.createAttributes());
		FabricDefaultAttributeRegistry.register(TURTLE, Turtle.createAttributes());
		FabricDefaultAttributeRegistry.register(ENDERLOTL, Enderman.createAttributes());
		FabricDefaultAttributeRegistry.register(VILLAGER, Villager.createAttributes());

		// Animals spawn on any solid ground in the light (the dimension has no grass); turtles on its
		// golden sand or real sand by the sea; enderlotls in the dark, like endermen.
		SpawnPlacements.register(COW, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AxolotlMobs::onLitGround);
		SpawnPlacements.register(HORSE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AxolotlMobs::onLitGround);
		SpawnPlacements.register(SHEEP, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AxolotlMobs::onLitGround);
		SpawnPlacements.register(TURTLE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, reason, pos, random) -> pos.getY() < level.getSeaLevel() + 4 && onSand(level, pos) && onLitGround(type, level, reason, pos, random));
		SpawnPlacements.register(ENDERLOTL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);

		ResourceKey<Item> pearl = ResourceKey.create(Registries.ITEM, DecorativeAxolotlBlocks.id("axolotl_pearl"));
		AXOLOTL_PEARL = Registry.register(BuiltInRegistries.ITEM, pearl,
			new EnderpearlItem(new Item.Properties().setId(pearl).stacksTo(16).useCooldown(1.0F)));
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DecorativeAxolotlBlocks.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static <T extends Mob> boolean onLitGround(EntityType<T> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos,
			net.minecraft.util.RandomSource random) {
		return level.getBlockState(pos.below()).isSolid() && (EntitySpawnReason.ignoresLightRequirements(reason) || level.getRawBrightness(pos, 0) > 8);
	}

	/**
	 * How much an axolotl animal likes to walk to a spot: head blocks, the Axolotl Dimension's ground,
	 * as much as vanilla animals like grass. Elsewhere vanilla goes by the light, below zero in the dark,
	 * and a mob may only spawn where this is at least zero; as the light is not worked out yet while
	 * chunks generate, that would keep them from spawning with the world on snow and stone, so it is
	 * never below zero here (the spawn rules check the light themselves).
	 */
	static float walkTargetValue(LevelReader level, BlockPos pos, float vanilla) {
		return level.getBlockState(pos.below()).getBlock() instanceof AxolotlHeadBlock ? 10.0F : Math.max(0.0F, vanilla);
	}

	private static boolean onSand(LevelAccessor level, BlockPos pos) {
		var below = level.getBlockState(pos.below());
		return below.is(BlockTags.SAND) || below.is(AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.GOLD));
	}
}
