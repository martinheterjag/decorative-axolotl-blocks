package decorativeaxolotlblocks.dimension;

import com.mojang.serialization.MapCodec;

import decorativeaxolotlblocks.CaseGlass;
import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.beds.AxolotlBeds;
import decorativeaxolotlblocks.cacti.Axocacti;
import decorativeaxolotlblocks.cacti.AxocactusBlock;
import decorativeaxolotlblocks.block.AxolotlHeadBlock;
import decorativeaxolotlblocks.chests.AxolotlChestBlock;
import decorativeaxolotlblocks.chests.AxolotlChests;
import net.minecraft.world.level.block.Block;
import decorativeaxolotlblocks.mobs.AxolotlVillager;
import decorativeaxolotlblocks.mobs.AxolotlMobs;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import decorativeaxolotlblocks.lanterns.AxolotlLanternBlock;
import decorativeaxolotlblocks.lanterns.AxolotlLanterns;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * World generation for the Axolotl Dimension that data alone cannot do: schools of axolotls in the
 * rivers, three strange buildings with axolotl chests full of the mod's things, and tropical islands
 * with axolotl palms in the ocean.
 */
public final class AxolotlDimensionFeatures {
	public static final ResourceKey<LootTable> BUILDING_LOOT =
		ResourceKey.create(Registries.LOOT_TABLE, DecorativeAxolotlBlocks.id("chests/axolotl_dimension_building"));

	private AxolotlDimensionFeatures() {
	}

	public static void register() {
		register("axolotl_school", AxolotlSchool.CODEC);
		register("axolotl_head_house", HeadHouse.CODEC);
		register("axolotl_upside_down_tower", UpsideDownTower.CODEC);
		register("axolotl_aquarium", Aquarium.CODEC);
		register("axolotl_island", TropicalIsland.CODEC);
		register("axocactus", AxocactusColumn.CODEC);
	}

	private static void register(String name, MapCodec<? extends Feature> codec) {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, DecorativeAxolotlBlocks.id(name), codec);
	}

	static Axolotl.Variant randomVariant(RandomSource random) {
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		return variants[random.nextInt(variants.length)];
	}

	/** Spawns a persistent axolotl of a random colour, blue as likely as the rest. */
	static void spawnAxolotl(WorldGenLevel level, RandomSource random, BlockPos pos) {
		Axolotl axolotl = EntityTypes.AXOLOTL.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
		if (axolotl == null) {
			return;
		}
		axolotl.setPersistenceRequired();
		axolotl.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
		axolotl.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		axolotl.setComponent(DataComponents.AXOLOTL_VARIANT, randomVariant(random));
		level.addFreshEntityWithPassengers(axolotl);
	}

	static boolean isWater(WorldGenLevel level, BlockPos pos) {
		return level.getFluidState(pos).is(Fluids.WATER);
	}

	/** A group of axolotls swimming in the water at the origin. */
	public record AxolotlSchool() implements Feature {
		public static final MapCodec<AxolotlSchool> CODEC = MapCodec.unit(AxolotlSchool::new);

		@Override
		public MapCodec<AxolotlSchool> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			if (!isWater(level, origin)) {
				return false;
			}
			int count = 2 + random.nextInt(4);
			for (int i = 0; i < count; i++) {
				BlockPos pos = origin.offset(random.nextInt(5) - 2, random.nextInt(2), random.nextInt(5) - 2);
				spawnAxolotl(level, random, isWater(level, pos) ? pos : origin);
			}
			return true;
		}
	}

	/**
	 * Places blocks relative to a building's origin and front. Local x runs to the right, y up and z
	 * toward the front, so the same plan can face any way.
	 */
	/** The job site blocks a building can have. */
	static final Block[] WORKSTATIONS = {Blocks.LECTERN, Blocks.COMPOSTER, Blocks.BARREL, Blocks.BLAST_FURNACE, Blocks.SMOKER,
		Blocks.CARTOGRAPHY_TABLE, Blocks.FLETCHING_TABLE, Blocks.SMITHING_TABLE, Blocks.STONECUTTER, Blocks.LOOM, Blocks.BREWING_STAND,
		Blocks.CAULDRON, Blocks.GRINDSTONE};

	static final class Plan {
		final WorldGenLevel level;
		final BlockPos origin;
		final Direction front;
		final Direction right;

		Plan(WorldGenLevel level, BlockPos origin, Direction front) {
			this.level = level;
			this.origin = origin;
			this.front = front;
			this.right = front.getClockWise();
		}

		BlockPos at(int x, int y, int z) {
			return origin.relative(right, x).above(y).relative(front, z);
		}

		/** The world direction of a local one: +x right, -x left, +z front, -z back. */
		Direction dir(int dx, int dz) {
			if (dx > 0) {
				return right;
			}
			if (dx < 0) {
				return right.getOpposite();
			}
			return dz >= 0 ? front : front.getOpposite();
		}

		void set(int x, int y, int z, BlockState state) {
			level.setBlock(at(x, y, z), state, 2);
		}

		void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
			for (int x = x0; x <= x1; x++) {
				for (int y = y0; y <= y1; y++) {
					for (int z = z0; z <= z1; z++) {
						set(x, y, z, state);
					}
				}
			}
		}

		/**
		 * Clears the space (out to {@code clear}) and whole trees nearby, fills under the building (out to
		 * {@code base}) with the foundation down to the ground, and patches holes around it with the ground
		 * it stands on.
		 */
		void prepare(int clear, int base, int height, BlockState foundation) {
			BlockState found = level.getBlockState(at(0, -1, 0));
			BlockState ground = AxolotlDimension.isGround(found) ? found : head(Axolotl.Variant.LUCY, AxolotlDimension.GROUND_FACING);
			int reach = clear + 4;
			for (int x = -reach; x <= reach; x++) {
				for (int z = -reach; z <= reach; z++) {
					boolean inside = Math.abs(x) <= clear && Math.abs(z) <= clear;
					boolean under = Math.abs(x) <= base && Math.abs(z) <= base;
					for (int y = -2; y <= height + 8; y++) {
						BlockState state = level.getBlockState(at(x, y, z));
						if (y >= 0 && inside ? !state.isAir() : AxolotlDimension.isTreeBlock(state)) {
							set(x, y, z, Blocks.AIR.defaultBlockState());
						}
					}
					for (int y = -1; y >= -12; y--) {
						BlockState state = level.getBlockState(at(x, y, z));
						if (state.isSolid() && !AxolotlDimension.isTreeBlock(state) && (y < -1 || !under)) {
							break;
						}
						if (!under && y < -3) {
							break;
						}
						set(x, y, z, under ? foundation : y == -1 ? ground : AxolotlDimension.CHISELED_STONE.defaultBlockState());
					}
				}
			}
		}

		BlockState head(Axolotl.Variant variant, Direction facing) {
			return AxolotlHeadBlocks.BLOCKS.get(variant).defaultBlockState().setValue(AxolotlHeadBlock.FACING, facing);
		}

		void chest(int x, int y, int z, Direction facing, RandomSource random) {
			AxolotlChestBlock chest = AxolotlChests.BLOCKS.get(randomVariant(random));
			set(x, y, z, chest.defaultBlockState().setValue(AxolotlChestBlock.FACING, facing));
			RandomizableContainer.setBlockEntityLootTable(level, random, at(x, y, z), BUILDING_LOOT);
		}

		void lantern(int x, int y, int z, boolean hanging, RandomSource random) {
			AxolotlLanternBlock lantern = AxolotlLanterns.get(randomVariant(random), random.nextBoolean(), random.nextInt(4) == 0);
			set(x, y, z, lantern.defaultBlockState().setValue(LanternBlock.HANGING, hanging).setValue(AxolotlLanternBlock.FACING, front));
		}

		/** A bed with its head at the given spot and its foot one step toward the front. */
		void bed(int x, int y, int z, RandomSource random) {
			BlockState bed = AxolotlBeds.bed(randomVariant(random), random.nextBoolean()).defaultBlockState()
				.setValue(BlockStateProperties.HORIZONTAL_FACING, front.getOpposite());
			set(x, y, z, bed.setValue(BlockStateProperties.BED_PART, BedPart.HEAD));
			set(x, y, z + 1, bed.setValue(BlockStateProperties.BED_PART, BedPart.FOOT));
		}

		/** A random job site block, so the axolotl villagers living here can take a job. */
		void workstation(int x, int y, int z, RandomSource random) {
			Block block = WORKSTATIONS[random.nextInt(WORKSTATIONS.length)];
			BlockState state = block.defaultBlockState();
			if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
				state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, front);
			}
			set(x, y, z, state);
		}

		/** An axolotl villager, with no job yet: it takes the job of a free job site block nearby. */
		void villager(int x, int y, int z, RandomSource random) {
			BlockPos pos = at(x, y, z);
			AxolotlVillager villager = AxolotlMobs.VILLAGER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (villager == null) {
				return;
			}
			villager.setPersistenceRequired();
			villager.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
			villager.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
			level.addFreshEntityWithPassengers(villager);
		}

		void ladder(int x, int y, int z, Direction facing) {
			set(x, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing));
		}
	}

	/**
	 * Finds dry, fairly flat ground (head blocks the surface rules made) for a building of the given radius under the origin, looking
	 * past trees. Returns the first free block above the ground, or null.
	 */
	static BlockPos findGround(WorldGenLevel level, BlockPos origin, int radius) {
		BlockPos ground = groundBelow(level, origin);
		if (ground == null) {
			return null;
		}
		for (int dx = -radius; dx <= radius; dx += radius) {
			for (int dz = -radius; dz <= radius; dz += radius) {
				BlockPos corner = groundBelow(level, new BlockPos(ground.getX() + dx, ground.getY() + 6, ground.getZ() + dz));
				if (corner == null || Math.abs(corner.getY() - ground.getY()) > 3) {
					return null;
				}
			}
		}
		return ground;
	}

	private static BlockPos groundBelow(WorldGenLevel level, BlockPos start) {
		BlockPos.MutableBlockPos pos = start.mutable();
		for (int i = 0; i < 24; i++) {
			BlockState state = level.getBlockState(pos);
			if (state.isSolid() && !AxolotlDimension.isTreeBlock(state)) {
				return AxolotlDimension.isGround(state) ? pos.above().immutable() : null;
			}
			if (!state.getFluidState().isEmpty()) {
				return null;
			}
			pos.move(Direction.DOWN);
		}
		return null;
	}

	static Direction randomFront(RandomSource random) {
		return Direction.Plane.HORIZONTAL.getRandomDirection(random);
	}

	/** The colour of a head's gills: the next colour along, so they always stand out. */
	static Axolotl.Variant gillColour(Axolotl.Variant variant) {
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		return variants[(variant.ordinal() + 1) % variants.length];
	}

	/**
	 * A giant axolotl head to live in: a shell of head blocks with eyes, gills on the sides and the
	 * mouth for a door. Inside are a bed, lanterns and a chest.
	 */
	public record HeadHouse() implements Feature {
		public static final MapCodec<HeadHouse> CODEC = MapCodec.unit(HeadHouse::new);
		private static final int R = 4;
		private static final int TOP = 6;

		@Override
		public MapCodec<HeadHouse> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			BlockPos ground = findGround(level, origin, R);
			if (ground == null) {
				return false;
			}
			Plan plan = new Plan(level, ground, randomFront(random));
			Axolotl.Variant colour = randomVariant(random);
			Axolotl.Variant gills = gillColour(colour);
			plan.prepare(R + 3, R, TOP + 2, AxolotlDimension.CHISELED_STONE.defaultBlockState());
			plan.fill(-R, -1, -R, R, -1, R, AxolotlDimension.CHISELED_STONE.defaultBlockState());

			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					boolean edgeX = Math.abs(x) == R;
					boolean edgeZ = Math.abs(z) == R;
					for (int y = 0; y <= TOP; y++) {
						if (y == TOP && edgeX && edgeZ) {
							continue; // rounded top corners
						}
						if (y == TOP) {
							plan.set(x, y, z, plan.head(colour, plan.dir(edgeX ? x : 0, edgeZ ? z : 1)));
						} else if (edgeX || edgeZ) {
							plan.set(x, y, z, plan.head(colour, plan.dir(edgeX ? x : 0, edgeZ ? z : 0)));
						}
					}
				}
			}
			// Eyes and the mouth.
			plan.set(-2, 4, R, Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState());
			plan.set(2, 4, R, Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState());
			plan.fill(-1, 0, R, 1, 1, R, Blocks.AIR.defaultBlockState());
			// Three gill stalks on each side, fanning up and out.
			for (int side = -1; side <= 1; side += 2) {
				for (int s = 0; s < 3; s++) {
					int z = 1 - s;
					int y = 3 + s;
					for (int step = 0; step < 2 + (s == 1 ? 1 : 0); step++) {
						plan.set(side * (R + 1 + step), y + step, z, plan.head(gills, plan.dir(side, 0)));
					}
				}
			}
			// Inside.
			plan.chest(0, 0, -R + 1, plan.front, random);
			plan.bed(-R + 1, 0, -R + 1, random);
			plan.bed(R - 1, 0, -R + 1, random);
			plan.lantern(0, TOP - 1, 0, true, random);
			plan.lantern(-R + 1, 0, R - 1, false, random);
			plan.lantern(R - 1, 0, R - 1, false, random);
			// Two axolotl villagers, one for each bed, and a job site for one of them.
			plan.workstation(-R + 1, 0, 0, random);
			plan.villager(-1, 0, 0, random);
			plan.villager(1, 0, -1, random);
			return true;
		}
	}

	/**
	 * A tower standing on its tip: a thin stem with a ladder up to an upside-down stepped pyramid, and on
	 * top of that a room with axolotl windows, a pointed roof of head blocks and a chest.
	 */
	public record UpsideDownTower() implements Feature {
		public static final MapCodec<UpsideDownTower> CODEC = MapCodec.unit(UpsideDownTower::new);
		private static final int STEM = 7;
		private static final int R = 5;

		@Override
		public MapCodec<UpsideDownTower> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			BlockPos ground = findGround(level, origin, 2);
			if (ground == null) {
				return false;
			}
			Plan plan = new Plan(level, ground, randomFront(random));
			BlockState stone = AxolotlDimension.CHISELED_STONE.defaultBlockState();
			Axolotl.Variant colour = randomVariant(random);
			Direction ladderFacing = plan.front;
			int floor = STEM + R - 1; // the top of the upside-down pyramid
			int roomTop = floor + 4;
			plan.prepare(R, 1, roomTop + R, stone);
			plan.fill(-1, -1, -1, 1, -1, 1, stone);

			// The stem, hollow for the ladder, with a door at the front.
			plan.fill(-1, 0, -1, 1, STEM, 1, stone);
			for (int y = 0; y <= floor; y++) {
				plan.ladder(0, y, 0, ladderFacing);
			}
			plan.set(0, 0, 1, Blocks.AIR.defaultBlockState());
			plan.set(0, 1, 1, Blocks.AIR.defaultBlockState());
			// The upside-down pyramid, widening by one each layer.
			for (int y = STEM + 1; y <= floor; y++) {
				int r = y - STEM + 1;
				for (int x = -r; x <= r; x++) {
					for (int z = -r; z <= r; z++) {
						if (x != 0 || z != 0) {
							plan.set(x, y, z, stone);
						}
					}
				}
			}
			// The room: stone corners and a band of axolotl windows.
			for (int y = floor + 1; y <= roomTop; y++) {
				for (int x = -R; x <= R; x++) {
					for (int z = -R; z <= R; z++) {
						boolean edgeX = Math.abs(x) == R;
						boolean edgeZ = Math.abs(z) == R;
						if (!edgeX && !edgeZ) {
							continue;
						}
						boolean window = !(edgeX && edgeZ) && (y == floor + 2 || y == floor + 3) && (x + z) % 2 == 0;
						if (window) {
							Direction out = plan.dir(edgeX ? x : 0, edgeZ ? z : 0);
							plan.set(x, y, z, ModBlocks.get(CaseGlass.ALL.get(random.nextInt(CaseGlass.ALL.size())), randomVariant(random),
								random.nextBoolean()).defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, out));
						} else {
							plan.set(x, y, z, stone);
						}
					}
				}
			}
			// A pointed roof of head blocks.
			for (int r = R; r >= 0; r--) {
				int y = roomTop + 1 + (R - r);
				for (int x = -r; x <= r; x++) {
					for (int z = -r; z <= r; z++) {
						if (Math.abs(x) == r || Math.abs(z) == r) {
							plan.set(x, y, z, plan.head(colour, plan.dir(Math.abs(x) == r ? x : 0, Math.abs(z) == r ? z : 1)));
						}
					}
				}
			}
			// Inside the room.
			plan.chest(0, floor + 1, -R + 1, plan.front, random);
			plan.bed(-R + 1, floor + 1, -R + 1, random);
			plan.lantern(R - 1, floor + 1, -R + 1, false, random);
			plan.lantern(0, roomTop, 2, true, random);
			plan.lantern(0, STEM + 1, 2, false, random);
			plan.workstation(R - 1, floor + 1, 0, random);
			plan.villager(1, floor + 1, 0, random);
			return true;
		}
	}

	/**
	 * A glass tank of water with axolotls swimming in it, open at the top. A ladder leads up the front,
	 * and the chest waits on the bottom.
	 */
	public record Aquarium() implements Feature {
		public static final MapCodec<Aquarium> CODEC = MapCodec.unit(Aquarium::new);
		private static final int R = 5;
		private static final int TOP = 6;

		@Override
		public MapCodec<Aquarium> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			BlockPos ground = findGround(level, origin, R);
			if (ground == null) {
				return false;
			}
			Plan plan = new Plan(level, ground, randomFront(random));
			BlockState stone = AxolotlDimension.CHISELED_STONE.defaultBlockState();
			plan.prepare(R + 1, R, TOP + 1, stone);
			plan.fill(-R, -1, -R, R, -1, R, stone);
			plan.fill(-R + 1, -1, -R + 1, R - 1, -1, R - 1, plan.head(Axolotl.Variant.BLUE, plan.front));

			for (int x = -R; x <= R; x++) {
				for (int z = -R; z <= R; z++) {
					boolean edgeX = Math.abs(x) == R;
					boolean edgeZ = Math.abs(z) == R;
					for (int y = 0; y <= TOP; y++) {
						if (edgeX && edgeZ) {
							plan.set(x, y, z, stone);
						} else if (edgeX || edgeZ) {
							boolean axolotlGlass = y == 3 && (x + z) % 3 == 0;
							Direction out = plan.dir(edgeX ? x : 0, edgeZ ? z : 0);
							plan.set(x, y, z, axolotlGlass
								? ModBlocks.get(CaseGlass.CLEAR, randomVariant(random), random.nextBoolean()).defaultBlockState()
									.setValue(BlockStateProperties.HORIZONTAL_FACING, out)
								: Blocks.GLASS.defaultBlockState());
						} else if (y < TOP) {
							plan.set(x, y, z, Blocks.WATER.defaultBlockState());
						}
					}
				}
			}
			// Rocks of head blocks and a chest on a stone pedestal at the bottom.
			for (int i = 0; i < 5; i++) {
				int x = random.nextInt(2 * R - 3) - R + 2;
				int z = random.nextInt(2 * R - 3) - R + 2;
				if (Math.abs(x) > 1 || Math.abs(z) > 1) {
					plan.set(x, 0, z, plan.head(random.nextBoolean() ? Axolotl.Variant.CYAN : Axolotl.Variant.BLUE, plan.dir(0, 1)));
				}
			}
			plan.set(0, 0, 0, stone);
			plan.chest(0, 1, 0, plan.front, random);
			// The ladder up the front, on a stone column, and lanterns on the corners.
			for (int y = 0; y <= TOP; y++) {
				plan.set(0, y, R, stone);
				plan.ladder(0, y, R + 1, plan.front);
			}
			for (int x = -R; x <= R; x += 2 * R) {
				for (int z = -R; z <= R; z += 2 * R) {
					plan.lantern(x, TOP + 1, z, false, random);
				}
			}
			for (int i = 0; i < 4 + random.nextInt(3); i++) {
				spawnAxolotl(level, random, plan.at(random.nextInt(7) - 3, 2 + random.nextInt(3), random.nextInt(7) - 3));
			}
			// An axolotl villager keeps the aquarium, with a job site by the front.
			plan.workstation(3, 0, R + 1, random);
			plan.villager(-2, 0, R + 1, random);
			return true;
		}
	}

	/**
	 * A tropical island in the ocean: a low, round hill of golden head blocks (the dimension's sand) on
	 * chiseled sandstone, rising from the sea floor to a few blocks above the sea, with one to three
	 * axolotl palms on it.
	 */
	public record TropicalIsland() implements Feature {
		public static final MapCodec<TropicalIsland> CODEC = MapCodec.unit(TropicalIsland::new);

		@Override
		public MapCodec<TropicalIsland> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			int sea = generator.getSeaLevel();
			// The origin is on the sea floor; not too deep, and really under water.
			if (origin.getY() < sea - 24 || origin.getY() > sea - 3 || !isWater(level, origin.atY(sea - 1))) {
				return false;
			}
			int radius = 6 + random.nextInt(4);
			double stretchX = 0.8 + random.nextDouble() * 0.4;
			double stretchZ = 0.8 + random.nextDouble() * 0.4;
			BlockState sand = AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.GOLD).defaultBlockState()
				.setValue(AxolotlHeadBlock.FACING, AxolotlDimension.GROUND_FACING);
			BlockState sandstone = AxolotlDimension.CHISELED_SANDSTONE.defaultBlockState();
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int dx = -radius - 2; dx <= radius + 2; dx++) {
				for (int dz = -radius - 2; dz <= radius + 2; dz++) {
					double d = Math.sqrt(dx * dx / (stretchX * stretchX) + dz * dz / (stretchZ * stretchZ)) / radius;
					// A dome 3 above the sea in the middle, its edge sloping under the water.
					int top = sea - 2 + (int) Math.round(5 * (1 - d * d) + random.nextDouble() * 0.6);
					if (d > 1.25 || top < sea - 6) {
						continue;
					}
					int x = origin.getX() + dx;
					int z = origin.getZ() + dz;
					int floor = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, x, z);
					for (int y = floor; y <= top; y++) {
						level.setBlock(pos.set(x, y, z), y > top - 3 ? sand : sandstone, 2);
					}
				}
			}
			int palms = 1 + random.nextInt(3);
			for (int i = 0; i < palms; i++) {
				int dx = random.nextInt(radius) - radius / 2;
				int dz = random.nextInt(radius) - radius / 2;
				int x = origin.getX() + dx;
				int z = origin.getZ() + dz;
				// The heightmaps do not know about the island yet: look down for its top.
				int y = sea + 6;
				while (y > sea && level.isEmptyBlock(new BlockPos(x, y - 1, z))) {
					y--;
				}
				if (y > sea && level.getBlockState(new BlockPos(x, y - 1, z)).is(sand.getBlock())) {
					palm(level, random, new BlockPos(x, y, z));
				}
			}
			return true;
		}

		/**
		 * An axolotl palm: a trunk of brown head blocks leaning more and more one way, and fronds of pink
		 * head blocks hanging out and down from its top, like gills.
		 */
		static void palm(WorldGenLevel level, RandomSource random, BlockPos base) {
			BlockState trunk = AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.WILD).defaultBlockState()
				.setValue(AxolotlHeadBlock.FACING, AxolotlDimension.TREE_FACING);
			BlockState frond = AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.LUCY).defaultBlockState()
				.setValue(AxolotlHeadBlock.FACING, AxolotlDimension.TREE_FACING);
			Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			int height = 6 + random.nextInt(3);
			BlockPos top = base;
			for (int i = 0; i < height; i++) {
				int offset = (int) Math.round(3.0 * i * i / ((height - 1) * (height - 1)));
				top = base.above(i).relative(lean, offset);
				setIfFree(level, top, trunk);
			}
			BlockPos crown = top.above();
			setIfFree(level, crown, frond);
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dz == 0) {
						continue;
					}
					boolean straight = dx == 0 || dz == 0;
					int length = straight ? 4 : 3;
					for (int step = 1; step <= length; step++) {
						// Out level for two blocks, then drooping a block per step.
						int drop = Math.max(0, step - 2);
						setIfFree(level, crown.offset(dx * step, -drop, dz * step), frond);
					}
				}
			}
		}

		private static void setIfFree(WorldGenLevel level, BlockPos pos, BlockState state) {
			BlockState there = level.getBlockState(pos);
			if (there.isAir() || there.canBeReplaced()) {
				level.setBlock(pos, state, 2);
			}
		}
	}

	/**
	 * An axocactus of one to three blocks, looking a random way, now and then with a cactus flower on
	 * top, like vanilla's desert cacti. Placed here rather than with a block column so that each block
	 * knows whether it is the top (face and gills) or the bottom (legs).
	 */
	public record AxocactusColumn() implements Feature {
		public static final MapCodec<AxocactusColumn> CODEC = MapCodec.unit(AxocactusColumn::new);

		@Override
		public MapCodec<AxocactusColumn> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			AxocactusBlock block = Axocacti.AXOCACTUS;
			// Biased to short ones, as vanilla's are.
			int height = 1 + random.nextInt(random.nextInt(3) + 1);
			Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			int placed = 0;
			while (placed < height && level.isEmptyBlock(origin.above(placed))
					&& block.defaultBlockState().canSurvive(level, origin.above(placed))) {
				placed++;
			}
			if (placed == 0) {
				return false;
			}
			for (int i = 0; i < placed; i++) {
				level.setBlock(origin.above(i), block.defaultBlockState().setValue(AxocactusBlock.FACING, facing)
					.setValue(AxocactusBlock.TOP, i == placed - 1).setValue(AxocactusBlock.BOTTOM, i == 0), 2);
			}
			if (random.nextInt(4) == 0 && level.isEmptyBlock(origin.above(placed))) {
				level.setBlock(origin.above(placed), Blocks.CACTUS_FLOWER.defaultBlockState(), 2);
			}
			return true;
		}
	}
}
