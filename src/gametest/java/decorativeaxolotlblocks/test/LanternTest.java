package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.lanterns.AxolotlLanternBlock;
import decorativeaxolotlblocks.lanterns.AxolotlLanterns;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Axolotl lanterns: buckets on standing and hanging lanterns and soul lanterns, their light, and pictures by day and night. */
public class LanternTest extends AxolotlTestBase {
	public LanternTest() {
		super("lanterns");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		server.runCommand("fill -12 -60 26 12 -50 44 air");
		server.runCommand("kill @e[type=!player]");

		// A standing lantern and an adult axolotl.
		BlockPos standing = new BlockPos(-3, -60, 30);
		server.runCommand("setblock -3 -60 30 lantern");
		useBucket(context, server, standing, "lucy", false);
		check(server, standing, Axolotl.Variant.LUCY, false, false, false, 15);
		checkEmptyBucket(server);

		// A hanging soul lantern and a baby, far enough from the first lantern not to get its light.
		BlockPos hanging = new BlockPos(8, -59, 30);
		server.runCommand("setblock 8 -58 30 oak_planks");
		server.runCommand("setblock 8 -59 30 soul_lantern[hanging=true]");
		useBucket(context, server, hanging, "gold", true);
		check(server, hanging, Axolotl.Variant.GOLD, true, true, true, 10);

		// Every axolotl lantern in a row: adults standing in front, babies hanging behind.
		server.runCommand("fill -10 -60 26 10 -50 44 air");
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (int i = 0; i < variants.length; i++) {
			for (int soul = 0; soul < 2; soul++) {
				int x = -9 + i * 4 + soul * 2;
				String suffix = soul == 1 ? "_axolotl_soul_lantern" : "_axolotl_lantern";
				server.runCommand("setblock " + x + " -60 32 decorative_axolotl_blocks:" + variants[i].getSerializedName() + suffix + "[facing=north]");
				server.runCommand("setblock " + x + " -57 35 oak_planks");
				server.runCommand("setblock " + x + " -58 35 decorative_axolotl_blocks:" + variants[i].getSerializedName() + "_baby" + suffix
					+ "[facing=north,hanging=true]");
			}
		}
		server.runCommand("tp @p 0.5 -58.6 27.0 0 18");
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_lanterns").withSize(1920, 1080));
		server.runCommand("tp @p -6.5 -59.3 30.0 0 18");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lanterns_close");
		server.runCommand("tp @p -9.5 -59.8 30.3 -30 5");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lantern_side");
		// Hanging ones up close, from the front and the side.
		server.runCommand("tp @p -8.5 -58.6 32.8 0 -5");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lanterns_hanging");
		server.runCommand("tp @p -10.6 -58.6 34.0 -60 -5");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lanterns_hanging_side");
		server.runCommand("tp @p 0.5 -58.6 39.0 180 18");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lanterns_back");

		// The items, as dropped on the ground.
		String[] items = {"lucy_axolotl_lantern", "gold_baby_axolotl_lantern", "cyan_axolotl_soul_lantern", "blue_baby_axolotl_soul_lantern"};
		for (int i = 0; i < items.length; i++) {
			server.runCommand("summon item " + (-1.0 + i * 0.7) + " -59.5 29.5 {Item:{id:\"decorative_axolotl_blocks:" + items[i]
				+ "\"},PickupDelay:32767s,NoGravity:1b,Age:-32768s}");
		}
		server.runCommand("tp @p 0.0 -60 27.6 0 20");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lantern_items");
		server.runCommand("kill @e[type=item]");

		// At night, under a roof, to see them glow.
		server.runCommand("time set midnight");
		server.runCommand("fill -12 -55 26 12 -55 44 stone");
		server.runCommand("tp @p 0.5 -58.6 27.0 0 18");
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_lanterns_night").withSize(1920, 1080));
		server.runCommand("tp @p -6.5 -59.3 30.0 0 18");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_lanterns_night_close");
		server.runCommand("time set noon");
		server.runCommand("fill -12 -55 26 12 -55 44 air");
	}

	private static void useBucket(ClientGameTestContext context, TestServerContext server, BlockPos pos, String variant, boolean baby) {
		server.runCommand("tp @p " + (pos.getX() + 0.5) + " -60 " + (pos.getZ() - 1.5) + " 0 30");
		server.runCommand("item replace entity @p hotbar.7 with minecraft:axolotl_bucket[minecraft:axolotl/variant=\"" + variant + "\""
			+ (baby ? ",minecraft:bucket_entity_data={Age:-24000}" : "") + "]");
		context.getInput().pressKey(options -> options.keyHotbarSlots[7]);
		context.waitTicks(5);
		context.getInput().lookAt(pos);
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
	}

	private static void check(TestServerContext server, BlockPos pos, Axolotl.Variant variant, boolean baby, boolean soul, boolean hanging, int light) {
		BlockState state = server.computeOnServer(s -> s.overworld().getBlockState(pos));
		if (!state.is(AxolotlLanterns.get(variant, baby, soul))) {
			throw new AssertionError("Expected " + AxolotlLanterns.name(variant, baby, soul) + " at " + pos + ", found " + state);
		}
		if (state.getValue(LanternBlock.HANGING) != hanging) {
			throw new AssertionError("Lantern at " + pos + " should " + (hanging ? "" : "not ") + "hang: " + state);
		}
		if (state.getValue(AxolotlLanternBlock.FACING) != net.minecraft.core.Direction.NORTH) {
			throw new AssertionError("Lantern at " + pos + " should look at the player, north: " + state);
		}
		int level = server.computeOnServer(s -> s.overworld().getBrightness(LightLayer.BLOCK, pos));
		if (level != light) {
			throw new AssertionError("Lantern at " + pos + " gives light " + level + ", expected " + light);
		}
	}

	private static void checkEmptyBucket(TestServerContext server) {
		boolean empty = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(7).is(Items.BUCKET));
		if (!empty) {
			throw new AssertionError("The bucket should be empty after making an axolotl lantern");
		}
	}
}
