package decorativeaxolotlblocks.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;

/**
 * Not a check but a picture: an axolotl house with every block and entity of the mod around it, and
 * the player in front of it in a full axolotl outfit, seen in third person. Used for the README and
 * the website.
 */
public class ShowcaseTest extends AxolotlTestBase {
	private static final String MOD = "decorative_axolotl_blocks:";

	public ShowcaseTest() {
		super("showcase");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		server.runCommand("fill -16 -60 -12 16 -45 22 air");
		server.runCommand("kill @e[type=!player]");
		buildHouse(server);
		buildYard(server);
		dressPlayer(server);

		// Looking at the house from the front right, the body turned a little so the pants' tail shows.
		server.runCommand("tp @p " + System.getProperty("showcase.pos", "-2.5 -60 -5.5 -18 16"));
		context.runOnClient(client -> {
			client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			client.options.fov().set(Integer.getInteger("showcase.fov", 75));
		});
		context.waitTicks(40);
		context.runOnClient(client -> {
			float body = client.player.getYRot() + Float.parseFloat(System.getProperty("showcase.body", "40"));
			client.player.yBodyRot = body;
			client.player.yBodyRotO = body;
		});
		context.waitTicks(20);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_house").withSize(1920, 1080));
		context.runOnClient(client -> {
			client.options.setCameraType(CameraType.FIRST_PERSON);
			client.options.fov().set(70);
		});
	}

	private static void buildHouse(final TestServerContext server) {
		String walls = MOD + "lucy_axolotl_head_block";
		String corners = MOD + "gold_axolotl_head_block";
		String roof = MOD + "blue_axolotl_head_";
		// Walls, each with the faces looking out; gold pillars at the corners.
		server.runCommand("fill -6 -60 8 6 -56 8 " + walls + "[facing=north]");
		server.runCommand("fill -6 -60 16 6 -56 16 " + walls + "[facing=south]");
		server.runCommand("fill -6 -60 9 -6 -56 15 " + walls + "[facing=west]");
		server.runCommand("fill 6 -60 9 6 -56 15 " + walls + "[facing=east]");
		for (int x : new int[] {-6, 6}) {
			server.runCommand("fill " + x + " -60 8 " + x + " -56 8 " + corners + "[facing=north]");
			server.runCommand("fill " + x + " -60 16 " + x + " -56 16 " + corners + "[facing=south]");
		}
		// A gable roof of stairs, its ridge a double slab with a slab on top.
		for (int k = 0; k < 5; k++) {
			int y = -55 + k;
			server.runCommand("fill -7 " + y + " " + (7 + k) + " 7 " + y + " " + (7 + k) + " " + roof + "stairs[facing=south]");
			server.runCommand("fill -7 " + y + " " + (17 - k) + " 7 " + y + " " + (17 - k) + " " + roof + "stairs[facing=north]");
			if (k < 4) {
				server.runCommand("fill -6 " + y + " " + (8 + k) + " -6 " + y + " " + (16 - k) + " " + walls + "[facing=west]");
				server.runCommand("fill 6 " + y + " " + (8 + k) + " 6 " + y + " " + (16 - k) + " " + walls + "[facing=east]");
			}
		}
		server.runCommand("fill -7 -51 12 7 -51 12 " + roof + "slab[type=double,facing=north]");
		server.runCommand("fill -7 -50 12 7 -50 12 " + roof + "slab[type=bottom,facing=north]");
		// The door.
		server.runCommand("setblock 0 -60 8 oak_door[facing=north,half=lower]");
		server.runCommand("setblock 0 -59 8 oak_door[facing=north,half=upper]");
		// Windows of axolotl glass, clear and stained, adults and babies.
		String[][] windows = {
			{"light_blue_stained_glass_with_lucy_axolotl", "glass_with_baby_gold_axolotl", "light_blue_stained_glass_with_cyan_axolotl"},
			{"glass_with_wild_axolotl", "light_blue_stained_glass_with_baby_blue_axolotl", "glass_with_gold_axolotl"},
		};
		for (int row = 0; row < 2; row++) {
			for (int i = 0; i < 3; i++) {
				String glass = windows[row][i];
				String other = windows[1 - row][2 - i];
				server.runCommand("setblock " + (-4 + i) + " " + (-58 - row) + " 8 " + MOD + glass + "[facing=north]");
				server.runCommand("setblock " + (2 + i) + " " + (-58 - row) + " 8 " + MOD + other + "[facing=north]");
			}
		}
		// A porch of slabs, and an axolotl chest each side of the door, one of them open.
		server.runCommand("fill -5 -60 7 -2 -60 7 " + MOD + "wild_axolotl_head_slab[type=bottom,facing=north]");
		server.runCommand("fill 2 -60 7 5 -60 7 " + MOD + "wild_axolotl_head_slab[type=bottom,facing=north]");
		server.runCommand("setblock -1 -60 7 " + MOD + "cyan_axolotl_chest[facing=north]");
		server.runCommand("setblock 1 -60 7 " + MOD + "gold_axolotl_chest[facing=north]");
		BlockPos open = new BlockPos(1, -60, 7);
		server.runOnServer(s -> s.overworld().blockEvent(open, s.overworld().getBlockState(open).getBlock(), 1, 1));
	}

	private static void buildYard(final TestServerContext server) {
		// A path up to the door.
		server.runCommand("fill 0 -61 -8 0 -61 6 dirt_path");
		// The statues: gold and iron by the path, copper further on.
		placeStatue(server, "golden", -3, 3);
		placeStatue(server, "iron", 3, 3);
		placeStatue(server, "copper", 6, 2);
		// Beds to sleep under the stars: an adult axolotl's and a baby's.
		placeBed(server, "lucy_axolotl_bed", 7, -2);
		placeBed(server, "gold_baby_axolotl_bed", 8, -2);
		// Cushions round a campfire.
		server.runCommand("setblock -5 -60 3 campfire");
		String[] cushions = {"lucy", "wild", "cyan", "blue"};
		double[][] around = {{-6.2, 3.5, 270}, {-3.8, 3.5, 90}, {-5, 2.3, 0}, {-5, 4.7, 180}};
		for (int i = 0; i < 4; i++) {
			server.runCommand("summon " + MOD + cushions[i] + "_axolotl_cushion " + (around[i][0] + 0.5) + " -60 " + around[i][1]
				+ " {Rotation:[" + (float) around[i][2] + "f,0f]}");
		}
		// A pond with an axolotl boat.
		server.runCommand("fill -12 -62 0 -9 -61 6 water");
		server.runCommand("summon " + MOD + "blue_axolotl_boat -10.5 -60.5 3.5 {Rotation:[30f,0f]}");
		// Some flowers.
		String[] flowers = {"poppy", "dandelion", "cornflower", "allium", "oxeye_daisy", "pink_tulip", "azure_bluet"};
		int[][] spots = {{-7, 0}, {2, -9}, {-6, -3}, {4, -5}, {-4, -10}, {7, -2}, {-9, -7}, {6, -9}, {-1, -12}, {9, -6},
			{-7, -12}, {3, -1}, {-3, -1}, {8, 7}, {-8, 9}};
		for (int i = 0; i < spots.length; i++) {
			server.runCommand("setblock " + spots[i][0] + " -60 " + spots[i][1] + " " + flowers[i % flowers.length]);
		}
		// Rails with an axolotl minecart.
		server.runCommand("fill 11 -60 -8 11 -60 10 rail");
		server.runCommand("summon " + MOD + "cyan_axolotl_minecart 11.5 -60 1.5");
	}

	private static void placeStatue(final TestServerContext server, final String material, final int x, final int z) {
		String id = MOD + material + "_axolotl_statue[facing=north,part=";
		server.runCommand("setblock " + x + " -60 " + z + " " + id + "pedestal]");
		server.runCommand("setblock " + x + " -59 " + (z - 1) + " " + id + "head]");
		server.runCommand("setblock " + x + " -59 " + z + " " + id + "body]");
		server.runCommand("setblock " + x + " -59 " + (z + 1) + " " + id + "tail]");
	}

	private static void placeBed(final TestServerContext server, final String bed, final int x, final int z) {
		server.runCommand("setblock " + x + " -60 " + (z + 1) + " " + MOD + bed + "[facing=south,part=head]");
		server.runCommand("setblock " + x + " -60 " + z + " " + MOD + bed + "[facing=south,part=foot]");
	}

	private static void dressPlayer(final TestServerContext server) {
		server.runCommand("clear @p");
		server.runCommand("item replace entity @p armor.head with " + MOD + "gold_axolotl_hood");
		server.runCommand("item replace entity @p armor.chest with " + MOD + "gold_axolotl_sweater");
		server.runCommand("item replace entity @p armor.legs with " + MOD + "gold_axolotl_pants");
		server.runCommand("item replace entity @p armor.feet with " + MOD + "gold_axolotl_slippers");
	}
}
