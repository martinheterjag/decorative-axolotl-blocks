package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.mobs.AxolotlMobs;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * The Axolotl Dimension's mobs, adults and young in a row to look at, enderlotls' axolotl pearls, and
 * throwing one. Where they spawn is checked by the biomes and dimension groups.
 */
public class MobTest extends AxolotlTestBase {
	private static final String NS = "decorative_axolotl_blocks:";

	public MobTest() {
		super("mobs");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		server.runCommand("fill -16 -60 24 16 -50 50 air");
		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -16 -61 24 16 -61 50 grass_block");

		// Adults in front, young behind them, standing still and facing the camera (north).
		String[] mobs = {"axolotl_cow", "axolotl_horse", "axolotl_sheep", "axolotl_turtle", "axolotl_villager", "enderlotl"};
		String[] extra = {"", ",equipment:{saddle:{id:\"minecraft:saddle\",count:1}}", ",Color:4b", "", ",VillagerData:{profession:\"minecraft:librarian\",level:1,type:\"minecraft:plains\"}", ""};
		for (int i = 0; i < mobs.length; i++) {
			double x = -10.0 + i * 4.0;
			String nbt = "{NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]" + extra[i] + "}";
			server.runCommand("summon " + NS + mobs[i] + " " + x + " -60 34 " + nbt);
			if (!mobs[i].equals("enderlotl")) {
				server.runCommand("summon " + NS + mobs[i] + " " + (x + 1.0) + " -60 38 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f],Age:-24000"
					+ extra[i] + "}");
			}
		}
		// Sheep of every colour.
		for (int c = 0; c < 16; c++) {
			server.runCommand("summon " + NS + "axolotl_sheep " + (-12.0 + c * 1.6) + " -60 44 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f],Color:"
				+ c + "b}");
		}
		server.runCommand("tp @p 0.5 -56.0 26.0 0 15");
		context.waitTicks(60);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_mobs").withSize(1920, 1080));
		server.runCommand("tp @p -9.5 -58.4 30.5 0 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_mobs_cow_horse");
		server.runCommand("tp @p -1.5 -58.4 30.5 0 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_mobs_sheep_turtle");
		server.runCommand("tp @p 6.5 -57.8 29.0 0 5");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_mobs_villager_enderlotl");
		// From the side and from behind: the gills and the villagers' tail fins, and z-fighting.
		server.runCommand("tp @p 1.5 -58.4 34.0 90 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_mobs_side");
		server.runCommand("tp @p 4.5 -58.4 40.0 160 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_mobs_back");
		// The horses from the side: the axolotl head at the front of the body, with no neck.
		server.runCommand("tp @p -2.0 -58.6 36.0 90 8");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_horse_side");
		server.runCommand("tp @p 3.6 -58.4 34.5 -90 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_villager_side");
		server.runCommand("tp @p 0.5 -57.0 39.5 0 20");
		context.waitTicks(20);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_sheep_colours").withSize(1920, 1080));

		// The axolotl villager takes a job site block next to it.
		server.runCommand("kill @e[type=!player]");
		server.runCommand("summon " + NS + "axolotl_villager 0.5 -60 30.5 {PersistenceRequired:1b}");
		server.runCommand("setblock 2 -60 30 lectern");
		context.waitTicks(600);
		String profession = server.computeOnServer(s -> s.overworld().getEntities(AxolotlMobs.VILLAGER, e -> true).stream()
			.map(v -> v.getVillagerData().profession().getRegisteredName()).findFirst().orElse("none found"));
		System.out.println("[MobTest] The axolotl villager by a lectern became: " + profession);
		if (!profession.equals("minecraft:librarian")) {
			throw new AssertionError("An axolotl villager next to a lectern should become a librarian, but is " + profession);
		}
		server.runCommand("kill @e[type=!player]");

		// Enderlotls drop axolotl pearls, not ender pearls.
		server.runCommand("clear @p");
		server.runCommand("gamemode creative @p");
		server.runCommand("summon " + NS + "enderlotl 0.5 -60 40.5 {NoAI:1b}");
		for (int i = 0; i < 20; i++) {
			server.runCommand("loot give @p kill @e[type=" + NS + "enderlotl,limit=1]");
		}
		int[] pearls = server.computeOnServer(s -> {
			Inventory inventory = player(s).getInventory();
			return new int[] {inventory.countItem(AxolotlMobs.AXOLOTL_PEARL), inventory.countItem(Items.ENDER_PEARL)};
		});
		System.out.println("[MobTest] 20 enderlotl drops: " + pearls[0] + " axolotl pearls, " + pearls[1] + " ender pearls");
		if (pearls[0] == 0 || pearls[1] != 0) {
			throw new AssertionError("Enderlotls should drop axolotl pearls and no ender pearls");
		}
		server.runCommand("kill @e[type=!player]");

		// A thrown axolotl pearl takes the player where it lands, like an ender pearl.
		server.runCommand("gamemode survival @p");
		server.runCommand("tp @p 0.5 -60 26.5 0 0");
		server.runCommand("item replace entity @p hotbar.6 with " + NS + "axolotl_pearl");
		context.getInput().pressKey(options -> options.keyHotbarSlots[6]);
		context.waitTicks(5);
		context.getInput().lookAt(0.0F, -10.0F);
		context.waitTicks(5);
		Vec3 before = server.computeOnServer(s -> player(s).position());
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(60);
		Vec3 after = server.computeOnServer(s -> player(s).position());
		System.out.println("[MobTest] Threw an axolotl pearl from " + before + ", landed at " + after);
		if (after.distanceTo(before) < 5.0) {
			throw new AssertionError("A thrown axolotl pearl should teleport the player: from " + before + " to " + after);
		}
		server.runCommand("kill @e[type=!player]");
		server.runCommand("summon item_display 0.5 -59.2 29.5 {item:{id:\"" + NS + "axolotl_pearl\",count:1},Rotation:[180f,0f]}");
		server.runCommand("tp @p 0.5 -60 28.3 0 15");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_pearl_item");
	}

	private static ServerPlayer player(net.minecraft.server.MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}
}
