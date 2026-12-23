package decorativeaxolotlblocks.test;

import java.util.Map;
import java.util.TreeMap;

import decorativeaxolotlblocks.dimension.AxolotlDimension;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Axolotl Dimension: lights a portal frame of mixed head blocks with a bucket of axolotl, goes
 * through, looks at the land, counts ores and comes back.
 */
public class DimensionTest extends AxolotlTestBase {
	private static final String HEAD = "decorative_axolotl_blocks:%s_axolotl_head_block";

	public DimensionTest() {
		super("dimension");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		// Axolotl chiseled stone: four from four chiseled stone bricks, and from stone and stone bricks in a stonecutter.
		ItemStack bricks = new ItemStack(Items.CHISELED_STONE_BRICKS);
		ItemStack crafted = TestHelpers.craft(server, 2, 2, java.util.List.of(bricks, bricks.copy(), bricks.copy(), bricks.copy()));
		if (!crafted.is(AxolotlDimension.CHISELED_STONE.asItem()) || crafted.getCount() != 4) {
			throw new AssertionError("Four chiseled stone bricks should make four axolotl chiseled stone, made " + crafted);
		}
		for (String source : new String[] {"stone", "stone_bricks"}) {
			String id = "axolotl_chiseled_stone_from_" + source + "_stonecutting";
			boolean found = server.computeOnServer(s -> s.getRecipeManager().byKey(net.minecraft.resources.ResourceKey.create(
				net.minecraft.core.registries.Registries.RECIPE, decorativeaxolotlblocks.DecorativeAxolotlBlocks.id(id))).isPresent());
			if (!found) {
				throw new AssertionError("Missing stonecutter recipe " + id);
			}
		}
		ItemStack vanilla = TestHelpers.craft(server, 1, 2, java.util.List.of(new ItemStack(Items.STONE_BRICK_SLAB), new ItemStack(Items.STONE_BRICK_SLAB)));
		if (!vanilla.is(Items.CHISELED_STONE_BRICKS)) {
			throw new AssertionError("The vanilla chiseled stone bricks recipe should still work, made " + vanilla);
		}

		server.runCommand("fill -6 -60 26 6 -50 34 air");
		// A 4x5 frame along x, of head blocks in every colour, at z = 30.
		String[] colours = {"lucy", "wild", "gold", "cyan", "blue"};
		int i = 0;
		for (int x = -1; x <= 2; x++) {
			for (int y = -61; y <= -57; y++) {
				if (x == -1 || x == 2 || y == -61 || y == -57) {
					server.runCommand("setblock " + x + " " + y + " 30 " + String.format(HEAD, colours[i++ % colours.length]) + "[facing=north]");
				}
			}
		}
		server.runCommand("tp @p 0.5 -60 27.5 0 30");
		server.runCommand("item replace entity @p hotbar.7 with minecraft:axolotl_bucket[minecraft:axolotl/variant=\"gold\"]");
		context.getInput().pressKey(options -> options.keyHotbarSlots[7]);
		context.waitTicks(5);
		// Aim at the top of the frame's bottom row, inside the frame: from eye height (-58.38), 2.7 blocks ahead and 1.62 down.
		context.getInput().lookAt(0.0F, 31.0F);
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		for (int x = 0; x <= 1; x++) {
			for (int y = -60; y <= -58; y++) {
				BlockPos pos = new BlockPos(x, y, 30);
				BlockState state = server.computeOnServer(s -> s.overworld().getBlockState(pos));
				if (!state.is(AxolotlDimension.PORTAL)) {
					throw new AssertionError("The frame should be filled with axolotl portal at " + pos + ", found " + state);
				}
			}
		}
		boolean emptied = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(7).is(Items.BUCKET));
		if (!emptied) {
			throw new AssertionError("The bucket should be empty after lighting the portal");
		}
		server.runCommand("tp @p 0.5 -59.5 25.0 0 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_portal");
		server.runCommand("tp @p 0.5 -59.5 28.2 0 0");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_portal_particles");

		// Through the portal, in survival, where it takes four seconds, and out of the portal on arrival.
		server.runCommand("gamemode survival @p");
		server.runCommand("tp @p 0.9 -60 30.5 0 0");
		waitForDimension(context, server, AxolotlDimension.LEVEL);
		BlockPos arrival = server.computeOnServer(s -> player(s).blockPosition());
		System.out.println("[DimensionTest] Arrived at " + arrival);
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p " + (arrival.getX() + 0.5) + " " + arrival.getY() + " "
			+ (arrival.getZ() - 0.5) + " 180 15");
		context.waitTicks(100);
		if (server.computeOnServer(s -> player(s).level().dimension()) != AxolotlDimension.LEVEL) {
			throw new AssertionError("The player should stay in the Axolotl Dimension after stepping out of the portal");
		}
		context.takeScreenshot("axolotl_dimension_arrival");
		BlockPos exitPortal = server.computeOnServer(s -> findPortalNear(s.getLevel(AxolotlDimension.LEVEL), arrival));
		if (exitPortal == null) {
			throw new AssertionError("There should be an axolotl portal where the player arrived, " + arrival);
		}

		// The land: from above, and looking across it, as a spectator so nobody falls.
		server.runCommand("gamemode spectator @p");
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p 0.5 150 -40.5 0 40");
		context.waitTicks(200);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_dimension_overview").withSize(1920, 1080));
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p 60.5 110 60.5 135 20");
		context.waitTicks(200);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_dimension_view").withSize(1920, 1080));
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p 200.5 120 200.5 -45 25");
		context.waitTicks(200);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_dimension_view_2").withSize(1920, 1080));

		// A river: the nearest place where the ground is below sea level, from the terrain noise alone.
		BlockPos river = server.computeOnServer(s -> findRiver(s.getLevel(AxolotlDimension.LEVEL)));
		System.out.println("[DimensionTest] Nearest river at " + river);
		if (river == null) {
			throw new AssertionError("There should be rivers within 1000 blocks");
		}
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p " + (river.getX() + 0.5) + " 90 " + (river.getZ() - 14.5) + " 0 40");
		context.waitTicks(200);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_dimension_river").withSize(1920, 1080));
		BlockState riverBed = server.computeOnServer(s -> {
			ServerLevel level = s.getLevel(AxolotlDimension.LEVEL);
			return level.getBlockState(level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, river).below());
		});
		System.out.println("[DimensionTest] River bed: " + riverBed);
		// Each biome has its own colour of river bed (see the biomes group).
		if (!(riverBed.getBlock() instanceof decorativeaxolotlblocks.block.AxolotlHeadBlock)) {
			throw new AssertionError("The river bed should be head blocks, found " + riverBed);
		}

		// Inside the rock: a room dug out at y 30, lit, looking at its wall.
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run fill 0 28 -6 6 33 6 air");
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p 3.5 29 5.5 180 10");
		server.runCommand("gamemode creative @p");
		server.runCommand("effect give @p minecraft:night_vision 60 0 true");
		context.waitTicks(60);
		context.takeScreenshot("axolotl_dimension_underground");
		server.runCommand("gamemode spectator @p");

		Map<String, Integer> ores = server.computeOnServer(s -> countOres(s.getLevel(AxolotlDimension.LEVEL)));
		System.out.println("[DimensionTest] Blocks in 48x48 columns of the Axolotl Dimension: " + ores);
		if (ores.getOrDefault("diamond", 0) == 0 || ores.getOrDefault("gold", 0) == 0 || ores.getOrDefault("iron", 0) == 0) {
			throw new AssertionError("There should be iron, gold and diamond ores: " + ores);
		}
		if (ores.getOrDefault("axolotl_chiseled_stone", 0) < 50_000 || ores.getOrDefault("stone", 0) > 0) {
			throw new AssertionError("Under the ground should be axolotl chiseled stone, not stone: " + ores);
		}
		if (ores.keySet().stream().noneMatch(name -> name.endsWith("_axolotl_head_block"))) {
			throw new AssertionError("The ground should be head blocks: " + ores);
		}

		// Life: axolotls in the water, and the strange buildings, each built where the ground is flat.
		String[] buildings = {"axolotl_head_house", "axolotl_upside_down_tower", "axolotl_aquarium"};
		for (int b = 0; b < buildings.length; b++) {
			int index = b;
			BlockPos built = server.computeOnServer(s -> buildOnFlatGround(s.getLevel(AxolotlDimension.LEVEL), buildings[index], 400 + 200 * index));
			System.out.println("[DimensionTest] Built " + buildings[b] + " at " + built);
			if (built == null) {
				throw new AssertionError("Could not find flat ground for " + buildings[b]);
			}
			server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p " + (built.getX() + 13.5) + " " + (built.getY() + 9)
				+ " " + (built.getZ() + 13.5) + " 135 25");
			context.waitTicks(120);
			context.takeScreenshot(TestScreenshotOptions.of(buildings[b]).withSize(1920, 1080));
			server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p " + (built.getX() - 12.5) + " " + (built.getY() + 6)
				+ " " + (built.getZ() - 12.5) + " -45 20");
			context.waitTicks(40);
			context.takeScreenshot(TestScreenshotOptions.of(buildings[b] + "_back").withSize(1920, 1080));
			// Axolotl villagers live there, with a job site block.
			int villagers = server.computeOnServer(s -> s.getLevel(AxolotlDimension.LEVEL).getEntities(decorativeaxolotlblocks.mobs.AxolotlMobs.VILLAGER,
				new net.minecraft.world.phys.AABB(built).inflate(24), e -> true).size());
			System.out.println("[DimensionTest] Axolotl villagers at the " + buildings[b] + ": " + villagers);
			if (villagers == 0) {
				throw new AssertionError("Axolotl villagers should live at the " + buildings[b]);
			}
		}

		// Buildings that came with the world: chests of the mod's things, and axolotls about.
		Map<String, Integer> life = server.computeOnServer(s -> surveyLife(s.getLevel(AxolotlDimension.LEVEL)));
		System.out.println("[DimensionTest] Within 12 chunks of the centre: " + life);
		if (life.getOrDefault("chests", 0) == 0) {
			throw new AssertionError("There should be buildings with axolotl chests within 12 chunks: " + life);
		}
		if (life.getOrDefault("mod_items", 0) == 0) {
			throw new AssertionError("The building chests should hold things from the mod: " + life);
		}
		if (life.getOrDefault("axolotls", 0) < 20) {
			throw new AssertionError("There should be lots of axolotls: " + life);
		}

		// And back, through the portal the player arrived at.
		server.runCommand("gamemode survival @p");
		server.runCommand("execute in decorative_axolotl_blocks:axolotl_dimension run tp @p " + (exitPortal.getX() + 0.5) + " " + exitPortal.getY()
			+ " " + (exitPortal.getZ() + 0.5));
		waitForDimension(context, server, Level.OVERWORLD);
		BlockPos back = server.computeOnServer(s -> player(s).blockPosition());
		if (back.distSqr(new BlockPos(0, -60, 30)) > 9) {
			throw new AssertionError("The player should come back at the first portal, but is at " + back);
		}
	}

	private static ServerPlayer player(net.minecraft.server.MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void waitForDimension(ClientGameTestContext context, TestServerContext server, ResourceKey<Level> dimension) {
		for (int t = 0; t < 600; t += 10) {
			context.waitTicks(10);
			if (server.computeOnServer(s -> player(s).level().dimension()) == dimension) {
				return;
			}
		}
		throw new AssertionError("The player should have gone to " + dimension.identifier());
	}

	private static BlockPos findPortalNear(ServerLevel level, BlockPos around) {
		for (BlockPos pos : BlockPos.betweenClosed(around.offset(-3, -3, -3), around.offset(3, 3, 3))) {
			if (level.getBlockState(pos).is(AxolotlDimension.PORTAL)) {
				return pos.immutable();
			}
		}
		return null;
	}

	private static BlockPos findRiver(ServerLevel level) {
		var generator = level.getChunkSource().getGenerator();
		var randomState = level.getChunkSource().randomState();
		for (int r = 0; r <= 1000; r += 8) {
			for (int i = -r; i <= r; i += 8) {
				for (int[] p : new int[][] {{i, -r}, {i, r}, {-r, i}, {r, i}}) {
					int height = generator.getBaseHeight(p[0], p[1], net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);
					if (height < level.getSeaLevel() - 2) {
						return new BlockPos(p[0], height, p[1]);
					}
				}
			}
		}
		return null;
	}

	/** Tries the building along a row of spots from (start, start) until one has ground flat enough. */
	private static BlockPos buildOnFlatGround(ServerLevel level, String name, int start) {
		net.minecraft.world.level.levelgen.feature.Feature feature = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.FEATURE)
			.getValueOrThrow(ResourceKey.create(net.minecraft.core.registries.Registries.FEATURE, decorativeaxolotlblocks.DecorativeAxolotlBlocks.id(name)));
		net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(name.hashCode());
		for (int k = 0; k < 40; k++) {
			int x = start + 24 * k;
			level.getChunk(x >> 4, start >> 4);
			BlockPos top = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, new BlockPos(x, 0, start));
			if (feature.place(level, level.getChunkSource().getGenerator(), random, top)) {
				return top;
			}
		}
		return null;
	}

	private static Map<String, Integer> surveyLife(ServerLevel level) {
		Map<String, Integer> counts = new TreeMap<>();
		for (int cx = -12; cx <= 12; cx++) {
			for (int cz = -12; cz <= 12; cz++) {
				for (var blockEntity : level.getChunk(cx, cz).getBlockEntities().values()) {
					if (blockEntity instanceof decorativeaxolotlblocks.chests.AxolotlChestBlockEntity chest
						&& decorativeaxolotlblocks.dimension.AxolotlDimensionFeatures.BUILDING_LOOT.equals(chest.getLootTable())) {
						counts.merge("chests", 1, Integer::sum);
						System.out.println("[DimensionTest] Building chest at " + chest.getBlockPos());
						chest.unpackLootTable(null);
						for (int slot = 0; slot < chest.getContainerSize(); slot++) {
							ItemStack stack = chest.getItem(slot);
							if (!stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("decorative_axolotl_blocks")) {
								counts.merge("mod_items", 1, Integer::sum);
							}
						}
					}
				}
			}
		}
		counts.put("axolotls", level.getEntities(net.minecraft.world.entity.EntityTypes.AXOLOTL,
			new net.minecraft.world.phys.AABB(-200, -64, -200, 200, 320, 200), e -> true).size());
		return counts;
	}

	private static Map<String, Integer> countOres(ServerLevel level) {
		Map<String, Integer> counts = new TreeMap<>();
		for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-24, -64, -24), new BlockPos(23, 100, 23))) {
			BlockState state = level.getBlockState(pos);
			String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
			if (name.endsWith("_axolotl_head_block") || name.equals("axolotl_chiseled_stone") || name.equals("stone")) {
				counts.merge(name, 1, Integer::sum);
			}
			if (name.endsWith("_ore")) {
				counts.merge(name.replace("deepslate_", "").replace("_ore", ""), 1, Integer::sum);
			}
		}
		return counts;
	}
}
