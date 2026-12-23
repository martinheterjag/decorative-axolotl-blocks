package decorativeaxolotlblocks.test;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.block.AxolotlHeadBlock;
import decorativeaxolotlblocks.cacti.Axocacti;
import decorativeaxolotlblocks.cacti.AxocactusBlock;
import decorativeaxolotlblocks.dimension.AxolotlDimension;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import decorativeaxolotlblocks.mobs.AxolotlMobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The Axolotl Dimension's biomes: the axocactus made from a cactus, the chiseled sandstone recipes, how
 * much of the dimension each biome covers, and for each biome its ground, trees, cacti or islands, with
 * pictures.
 */
public class BiomeTest extends AxolotlTestBase {
	private static final String IN_DIMENSION = "execute in decorative_axolotl_blocks:axolotl_dimension run ";
	private static final String[] FORESTS = {"axolotl_forest", "axolotl_cyan_forest", "axolotl_blue_forest", "axolotl_brown_forest"};
	/** Ground and trunk colour of each forest, as in FORESTS in tools/generate_resources.py. */
	private static final Axolotl.Variant[][] FOREST_COLOURS = {
		{Axolotl.Variant.LUCY, Axolotl.Variant.WILD}, {Axolotl.Variant.CYAN, Axolotl.Variant.BLUE},
		{Axolotl.Variant.BLUE, Axolotl.Variant.GOLD}, {Axolotl.Variant.WILD, Axolotl.Variant.LUCY}};

	public BiomeTest() {
		super("biomes");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		// Test worlds have mob spawning off; the biomes' animals spawn as their chunks generate.
		server.runCommand("gamerule spawn_mobs true");
		axocactus(context, server);
		chiseledSandstoneRecipes(server);

		Map<String, Integer> share = server.computeOnServer(s -> biomeShare(dimension(s)));
		System.out.println("[BiomeTest] Share of the dimension per biome, in %: " + share);
		for (String biome : new String[] {"axolotl_forest", "axolotl_cyan_forest", "axolotl_blue_forest", "axolotl_brown_forest",
				"axolotl_desert", "axolotl_mountains", "axolotl_ocean", "axolotl_meadow"}) {
			if (share.getOrDefault(biome, 0) == 0) {
				throw new AssertionError("There should be some " + biome + ": " + share);
			}
		}
		if (share.getOrDefault("axolotl_ocean", 0) > 40) {
			throw new AssertionError("The dimension should be mostly land: " + share);
		}

		server.runCommand("gamemode spectator @p");
		for (int i = 0; i < FORESTS.length; i++) {
			BlockPos at = visit(context, server, FORESTS[i]);
			Map<String, Integer> blocks = server.computeOnServer(s -> surface(dimension(s), at, 24));
			System.out.println("[BiomeTest] " + FORESTS[i] + " surface: " + blocks);
			String ground = FOREST_COLOURS[i][0].getSerializedName() + "_axolotl_head_block[south]";
			String trunk = FOREST_COLOURS[i][1].getSerializedName() + "_axolotl_head_block[east]";
			if (!ground.equals(mostCommon(blocks))) {
				throw new AssertionError(FORESTS[i] + " should have " + ground + " ground: " + blocks);
			}
			int trees = server.computeOnServer(s -> count(dimension(s), at, 24, trunk));
			if (trees == 0) {
				throw new AssertionError(FORESTS[i] + " should have trees with " + trunk + " trunks");
			}
		}

		BlockPos desert = visit(context, server, "axolotl_desert");
		Map<String, Integer> desertSurface = server.computeOnServer(s -> surface(dimension(s), desert, 24));
		System.out.println("[BiomeTest] axolotl_desert surface: " + desertSurface);
		if (!"gold_axolotl_head_block[south]".equals(mostCommon(desertSurface))) {
			throw new AssertionError("The desert's sand should be golden head blocks: " + desertSurface);
		}
		int sandstone = server.computeOnServer(s -> count(dimension(s), desert, 8, "axolotl_chiseled_sandstone"));
		int cacti = server.computeOnServer(s -> count(dimension(s), desert, 40, "axocactus"));
		System.out.println("[BiomeTest] Desert: " + sandstone + " chiseled sandstone below 17x17 columns, " + cacti + " axocactus blocks in 81x81");
		if (sandstone < 17 * 17 * 3 || cacti == 0) {
			throw new AssertionError("The desert should have chiseled sandstone under its sand and axocacti on it");
		}
		BlockPos cactus = server.computeOnServer(s -> find(dimension(s), desert, 40, "axocactus"));
		server.runCommand(IN_DIMENSION + "tp @p " + (cactus.getX() + 0.5) + " " + (cactus.getY() + 2) + " " + (cactus.getZ() - 4.5) + " 0 20");
		context.waitTicks(60);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_desert_axocactus").withSize(1920, 1080));

		BlockPos mountains = visit(context, server, "axolotl_mountains");
		int highest = server.computeOnServer(s -> highest(dimension(s), mountains, 96));
		System.out.println("[BiomeTest] Highest ground in the mountains: " + highest);
		if (highest < 120) {
			throw new AssertionError("The mountains should be high, but the highest ground is at " + highest);
		}

		int sheep = server.computeOnServer(s -> mobs(dimension(s), mountains, 96, AxolotlMobs.SHEEP));
		System.out.println("[BiomeTest] Axolotl sheep near the mountains: " + sheep);
		if (sheep == 0) {
			throw new AssertionError("Axolotl sheep should live in the mountains");
		}

		BlockPos meadow = visit(context, server, "axolotl_meadow");
		Map<String, Integer> meadowSurface = server.computeOnServer(s -> surface(dimension(s), meadow, 24));
		System.out.println("[BiomeTest] axolotl_meadow surface: " + meadowSurface);
		if (!"lucy_axolotl_head_block[south]".equals(mostCommon(meadowSurface))) {
			throw new AssertionError("The meadow's ground should be pink head blocks: " + meadowSurface);
		}
		int flowers = server.computeOnServer(s -> count(dimension(s), meadow, 24, "pink_tulip") + count(dimension(s), meadow, 24, "allium"));
		int horses = server.computeOnServer(s -> mobs(dimension(s), meadow, 96, AxolotlMobs.HORSE));
		int cows = server.computeOnServer(s -> mobs(dimension(s), meadow, 96, AxolotlMobs.COW));
		System.out.println("[BiomeTest] Meadow: " + flowers + " pink tulips and alliums, " + horses + " axolotl horses, " + cows + " axolotl cows");
		if (flowers < 20 || horses == 0) {
			throw new AssertionError("The meadow should have flowers and axolotl horses");
		}
		server.runCommand(IN_DIMENSION + "tp @p " + (meadow.getX() + 0.5) + " " + (meadow.getY() + 4) + " " + (meadow.getZ() - 10.5) + " 0 15");
		context.waitTicks(60);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_meadow_close").withSize(1920, 1080));

		BlockPos ocean = visit(context, server, "axolotl_ocean");
		BlockPos palm = server.computeOnServer(s -> findPalm(dimension(s), ocean, 96));
		System.out.println("[BiomeTest] Palm near the ocean at " + ocean + ": " + palm);
		if (palm == null) {
			throw new AssertionError("There should be islands with axolotl palms in the ocean near " + ocean);
		}
		int turtles = server.computeOnServer(s -> mobs(dimension(s), ocean, 128, AxolotlMobs.TURTLE));
		System.out.println("[BiomeTest] Axolotl turtles near the ocean: " + turtles);
		server.runCommand(IN_DIMENSION + "tp @p " + (palm.getX() + 14.5) + " " + (palm.getY() + 6) + " " + (palm.getZ() + 14.5) + " 135 15");
		context.waitTicks(120);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_ocean_island").withSize(1920, 1080));
	}

	/** Buckets on a cactus of three blocks, then a row of axocacti to look at. */
	private static void axocactus(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -6 -60 26 6 -50 40 air");
		server.runCommand("fill -6 -61 26 6 -61 40 sand");
		server.runCommand("setblock 0 -60 30 cactus");
		server.runCommand("setblock 0 -59 30 cactus");
		server.runCommand("setblock 0 -58 30 cactus");
		server.runCommand("tp @p 0.5 -60 27.5 0 10");
		server.runCommand("item replace entity @p hotbar.7 with minecraft:axolotl_bucket[minecraft:axolotl/variant=\"wild\"]");
		context.getInput().pressKey(options -> options.keyHotbarSlots[7]);
		context.waitTicks(5);
		context.getInput().lookAt(new BlockPos(0, -59, 30));
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		for (int y = -60; y <= -58; y++) {
			BlockPos pos = new BlockPos(0, y, 30);
			BlockState state = server.computeOnServer(s -> s.overworld().getBlockState(pos));
			if (!state.is(Axocacti.AXOCACTUS) || state.getValue(AxocactusBlock.TOP) != (y == -58) || state.getValue(AxocactusBlock.BOTTOM) != (y == -60)
					|| state.getValue(AxocactusBlock.FACING) != Direction.NORTH) {
				throw new AssertionError("The whole cactus should be an axocactus looking north, with its face on top and legs below, at " + pos + ": " + state);
			}
		}
		boolean emptied = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(7).is(Items.BUCKET));
		if (!emptied) {
			throw new AssertionError("The bucket should be empty after making an axocactus");
		}
		// It still hurts.
		server.runCommand("gamemode survival @p");
		server.runCommand("tp @p 0.5 -60 29.8 0 10");
		context.waitTicks(20);
		float health = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getHealth());
		server.runCommand("gamemode creative @p");
		server.runCommand("effect give @p minecraft:instant_health 1 5 true");
		if (health >= 20.0F) {
			throw new AssertionError("Touching an axocactus should hurt, like a cactus");
		}
		// One, two and three blocks high, facing the camera, and items.
		for (int h = 1; h <= 3; h++) {
			int x = -6 + h * 3;
			for (int y = 0; y < h; y++) {
				server.runCommand("setblock " + x + " " + (-60 + y) + " 33 decorative_axolotl_blocks:axocactus[facing=north,top=" + (y == h - 1)
					+ ",bottom=" + (y == 0) + "]");
			}
		}
		server.runCommand("summon item 4.5 -59.5 31.5 {Item:{id:\"decorative_axolotl_blocks:axocactus\"},PickupDelay:32767s,NoGravity:1b,Age:-32768s}");
		server.runCommand("summon item 5.5 -59.5 31.5 {Item:{id:\"decorative_axolotl_blocks:axolotl_chiseled_sandstone\"},PickupDelay:32767s,NoGravity:1b,Age:-32768s}");
		server.runCommand("tp @p 0.5 -58.6 26.5 0 10");
		context.waitTicks(40);
		context.takeScreenshot("axocacti");
		server.runCommand("tp @p -5.0 -58.4 30.0 -60 15");
		context.waitTicks(20);
		context.takeScreenshot("axocacti_side");
		server.runCommand("kill @e[type=item]");
	}

	private static void chiseledSandstoneRecipes(TestServerContext server) {
		ItemStack chiseled = new ItemStack(Items.CHISELED_SANDSTONE);
		ItemStack crafted = TestHelpers.craft(server, 2, 2, List.of(chiseled, chiseled.copy(), chiseled.copy(), chiseled.copy()));
		if (!crafted.is(AxolotlDimension.CHISELED_SANDSTONE.asItem()) || crafted.getCount() != 4) {
			throw new AssertionError("Four chiseled sandstone should make four axolotl chiseled sandstone, made " + crafted);
		}
		for (String source : new String[] {"sandstone", "cut_sandstone"}) {
			String id = "axolotl_chiseled_sandstone_from_" + source + "_stonecutting";
			boolean found = server.computeOnServer(s -> s.getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(
				net.minecraft.core.registries.Registries.RECIPE, DecorativeAxolotlBlocks.id(id))).isPresent());
			if (!found) {
				throw new AssertionError("Missing stonecutter recipe " + id);
			}
		}
	}

	private static ServerLevel dimension(net.minecraft.server.MinecraftServer server) {
		return server.getLevel(AxolotlDimension.LEVEL);
	}

	/** Finds the biome, well inside it, flies over it and takes a picture. */
	private static BlockPos visit(ClientGameTestContext context, TestServerContext server, String biome) {
		BlockPos at = server.computeOnServer(s -> findInside(dimension(s), biome));
		if (at == null) {
			throw new AssertionError("Could not find " + biome + " within 4000 blocks");
		}
		int top = server.computeOnServer(s -> {
			ServerLevel level = dimension(s);
			level.getChunk(at.getX() >> 4, at.getZ() >> 4);
			return level.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ());
		});
		System.out.println("[BiomeTest] " + biome + " at " + at + ", ground at " + top);
		server.runCommand(IN_DIMENSION + "tp @p " + (at.getX() + 0.5) + " " + (Math.max(top, 63) + 30) + " " + (at.getZ() - 40.5) + " 0 30");
		context.waitTicks(200);
		context.takeScreenshot(TestScreenshotOptions.of(biome).withSize(1920, 1080));
		return new BlockPos(at.getX(), top, at.getZ());
	}

	private static boolean is(Holder<Biome> holder, String biome) {
		return holder.is(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, DecorativeAxolotlBlocks.id(biome)));
	}

	/**
	 * The nearest spot of the biome whose neighbours 32 blocks away are the same biome too, and, unless
	 * it is the ocean, dry land; in the mountains, high up.
	 */
	private static BlockPos findInside(ServerLevel level, String biome) {
		var generator = level.getChunkSource().getGenerator();
		var randomState = level.getChunkSource().randomState();
		var source = generator.getBiomeSource().createUncachedResolver(randomState);
		for (int r = 0; r <= 4000; r += 32) {
			for (int i = -r; i <= r; i += 32) {
				for (int[] p : new int[][] {{i, -r}, {i, r}, {-r, i}, {r, i}}) {
					boolean inside = true;
					for (int[] d : new int[][] {{0, 0}, {32, 0}, {-32, 0}, {0, 32}, {0, -32}}) {
						Holder<Biome> holder = source.getNoiseBiome((p[0] + d[0]) >> 2, 16, (p[1] + d[1]) >> 2);
						if (!is(holder, biome)) {
							inside = false;
							break;
						}
					}
					if (inside && (biome.equals("axolotl_ocean")
							|| generator.getBaseHeight(p[0], p[1], Heightmap.Types.OCEAN_FLOOR_WG, level, randomState)
								> (biome.equals("axolotl_mountains") ? 130 : level.getSeaLevel() + 1))) {
						return new BlockPos(p[0], 64, p[1]);
					}
				}
			}
		}
		return null;
	}

	/** How much of a 5120 block square around the centre each biome covers, in %, at sea level. */
	private static Map<String, Integer> biomeShare(ServerLevel level) {
		var source = level.getChunkSource().getGenerator().getBiomeSource().createUncachedResolver(level.getChunkSource().randomState());
		Map<String, Integer> counts = new TreeMap<>();
		Map<String, Integer> high = new TreeMap<>();
		var generator = level.getChunkSource().getGenerator();
		var randomState = level.getChunkSource().randomState();
		int total = 0;
		for (int x = -2560; x <= 2560; x += 64) {
			for (int z = -2560; z <= 2560; z += 64) {
				Holder<Biome> holder = source.getNoiseBiome(x >> 2, 16, z >> 2);
				String key = holder.unwrapKey().map(k -> k.identifier().getPath()).orElse("?");
				counts.merge(key, 1, Integer::sum);
				int h = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);
				high.merge(key, h, Math::max);
				if (h > 130) {
					high.merge("over130_" + key, 1, Integer::sum);
				}
				total++;
			}
		}
		System.out.println("[BiomeTest] Highest ground per biome, and how often over 130: " + high);
		int all = total;
		counts.replaceAll((k, v) -> Math.round(100.0F * v / all));
		return counts;
	}

	private static String describe(BlockState state) {
		String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
		return state.getBlock() instanceof AxolotlHeadBlock ? name + "[" + state.getValue(AxolotlHeadBlock.FACING).getSerializedName() + "]" : name;
	}

	/** The top block of each dry column (not water, not trees) around the spot. */
	private static Map<String, Integer> surface(ServerLevel level, BlockPos at, int radius) {
		Map<String, Integer> counts = new TreeMap<>();
		for (int x = at.getX() - radius; x <= at.getX() + radius; x++) {
			for (int z = at.getZ() - radius; z <= at.getZ() + radius; z++) {
				BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1, z);
				BlockState state = level.getBlockState(pos);
				while ((state.isAir() || state.getBlock() instanceof AxolotlHeadBlock && state.getValue(AxolotlHeadBlock.FACING) == Direction.EAST)
						&& pos.getY() > 0) {
					state = level.getBlockState(pos.move(Direction.DOWN));
				}
				if (level.getFluidState(pos.above()).isEmpty()) {
					counts.merge(describe(state), 1, Integer::sum);
				}
			}
		}
		return counts;
	}

	private static String mostCommon(Map<String, Integer> counts) {
		return counts.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("");
	}

	/** How many blocks of the kind ({@link #describe}) there are from 40 below the surface to 30 above, around the spot. */
	private static int count(ServerLevel level, BlockPos at, int radius, String kind) {
		int n = 0;
		for (BlockPos pos : BlockPos.betweenClosed(at.offset(-radius, -40, -radius), at.offset(radius, 30, radius))) {
			if (describe(level.getBlockState(pos)).equals(kind)) {
				n++;
			}
		}
		return n;
	}

	private static BlockPos find(ServerLevel level, BlockPos at, int radius, String kind) {
		for (BlockPos pos : BlockPos.betweenClosed(at.offset(-radius, -20, -radius), at.offset(radius, 30, radius))) {
			if (describe(level.getBlockState(pos)).equals(kind)) {
				return pos.immutable();
			}
		}
		return null;
	}

	private static int mobs(ServerLevel level, BlockPos at, int radius, net.minecraft.world.entity.EntityType<?> type) {
		return level.getEntities(type, new net.minecraft.world.phys.AABB(at).inflate(radius, 200, radius), e -> true).size();
	}

	private static int highest(ServerLevel level, BlockPos at, int radius) {
		int top = 0;
		for (int x = at.getX() - radius; x <= at.getX() + radius; x += 4) {
			for (int z = at.getZ() - radius; z <= at.getZ() + radius; z += 4) {
				top = Math.max(top, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z));
			}
		}
		return top;
	}

	/** A palm trunk (brown head block facing east) above the sea, standing on golden sand. */
	private static BlockPos findPalm(ServerLevel level, BlockPos at, int radius) {
		int sea = level.getSeaLevel();
		for (int x = at.getX() - radius; x <= at.getX() + radius; x++) {
			for (int z = at.getZ() - radius; z <= at.getZ() + radius; z++) {
				int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
				for (int dy = 1; dy <= 12; dy++) {
					BlockPos below = new BlockPos(x, y - dy - 1, z);
					if (below.getY() < sea) {
						break;
					}
					if (describe(level.getBlockState(below)).equals("gold_axolotl_head_block[south]")
							&& describe(level.getBlockState(below.above())).equals("wild_axolotl_head_block[east]")) {
						return below.above();
					}
				}
			}
		}
		return null;
	}
}
