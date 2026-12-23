package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.beds.AxolotlBeds;
import decorativeaxolotlblocks.cacti.Axocacti;
import decorativeaxolotlblocks.cacti.PottedAxocactusBlock;
import decorativeaxolotlblocks.pots.AxolotlPots;
import decorativeaxolotlblocks.pots.PottedAxolotlBlock;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Potted axolotls and the potted axocactus: a bucket of axolotl on a flower pot, an empty bucket to take it out again, and pictures. */
public class PotTest extends AxolotlTestBase {
	public PotTest() {
		super("pots");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		server.runCommand("fill -12 -60 26 12 -50 44 air");
		server.runCommand("kill @e[type=!player]");

		// An adult and a baby put in flower pots.
		BlockPos adult = new BlockPos(-3, -60, 30);
		server.runCommand("setblock -3 -60 30 flower_pot");
		useItem(context, server, adult, "minecraft:axolotl_bucket[minecraft:axolotl/variant=\"lucy\"]");
		check(server, adult, Axolotl.Variant.LUCY, false);
		checkHeld(server, Items.BUCKET, null, false, "The bucket should be empty after potting an axolotl");

		BlockPos baby = new BlockPos(3, -60, 30);
		server.runCommand("setblock 3 -60 30 flower_pot");
		useItem(context, server, baby, "minecraft:axolotl_bucket[minecraft:axolotl/variant=\"blue\",minecraft:bucket_entity_data={Age:-24000}]");
		check(server, baby, Axolotl.Variant.BLUE, true);

		// An empty bucket takes the baby out again, leaving the flower pot.
		useItem(context, server, baby, "minecraft:bucket");
		BlockState emptied = server.computeOnServer(s -> s.overworld().getBlockState(baby));
		if (!emptied.is(Blocks.FLOWER_POT)) {
			throw new AssertionError("An empty bucket should leave an empty flower pot, found " + emptied);
		}
		checkHeld(server, Items.AXOLOTL_BUCKET, Axolotl.Variant.BLUE, true, "The empty bucket should hold the blue baby axolotl");

		// An axocactus put in a flower pot by hand looks at the player; an empty hand takes it out again.
		BlockPos cactus = new BlockPos(0, -60, 30);
		server.runCommand("setblock 0 -60 30 flower_pot");
		useItem(context, server, cactus, "decorative_axolotl_blocks:axocactus");
		BlockState potted = server.computeOnServer(s -> s.overworld().getBlockState(cactus));
		if (!potted.is(Axocacti.POTTED_AXOCACTUS) || potted.getValue(PottedAxocactusBlock.FACING) != Direction.NORTH) {
			throw new AssertionError("Expected a potted axocactus looking north at " + cactus + ", found " + potted);
		}
		useItem(context, server, cactus, "air");
		BlockState unpotted = server.computeOnServer(s -> s.overworld().getBlockState(cactus));
		if (!unpotted.is(Blocks.FLOWER_POT)) {
			throw new AssertionError("An empty hand should take the axocactus out of the pot, found " + unpotted);
		}
		boolean gotCactus = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().contains(new ItemStack(Axocacti.AXOCACTUS)));
		if (!gotCactus) {
			throw new AssertionError("The axocactus taken out of the pot should be in the player's inventory");
		}

		// Every potted axolotl in a row on a shelf: adults in front, babies behind.
		server.runCommand("fill -10 -60 26 10 -50 44 air");
		server.runCommand("fill -10 -60 32 10 -60 35 spruce_planks");
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (int i = 0; i < variants.length; i++) {
			int x = -8 + i * 4;
			String v = variants[i].getSerializedName();
			server.runCommand("setblock " + x + " -59 32 decorative_axolotl_blocks:potted_" + v + "_axolotl[facing=north]");
			server.runCommand("setblock " + (x + 1) + " -59 33 decorative_axolotl_blocks:potted_" + v + "_baby_axolotl[facing=north]");
		}
		// Potted axocacti at both ends of the shelf, looking different ways.
		server.runCommand("setblock -10 -59 33 decorative_axolotl_blocks:potted_axocactus[facing=north]");
		server.runCommand("setblock 10 -59 33 decorative_axolotl_blocks:potted_axocactus[facing=west]");
		server.runCommand("tp @p 0.5 -58.0 27.0 0 20");
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of("potted_axolotls").withSize(1920, 1080));
		server.runCommand("tp @p -7.0 -58.6 30.6 0 20");
		context.waitTicks(20);
		context.takeScreenshot("potted_axolotls_close");
		// From the side and from behind, to see the tail and look for z-fighting.
		server.runCommand("tp @p -9.6 -58.5 32.0 -90 22");
		context.waitTicks(20);
		context.takeScreenshot("potted_axolotl_side");
		server.runCommand("tp @p -7.5 -58.5 35.0 180 25");
		context.waitTicks(20);
		context.takeScreenshot("potted_axolotl_back");

		// The potted axocactus close up, from the front, the side and behind.
		server.runCommand("tp @p -9.5 -58.9 30.6 0 12");
		context.waitTicks(20);
		context.takeScreenshot("potted_axocactus_close");
		server.runCommand("tp @p -12.2 -58.9 33.5 -90 12");
		context.waitTicks(20);
		context.takeScreenshot("potted_axocactus_side");
		server.runCommand("tp @p -9.5 -58.4 35.3 180 25");
		context.waitTicks(20);
		context.takeScreenshot("potted_axocactus_back");

		// The items, as dropped on the ground.
		String[] items = {"potted_lucy_axolotl", "potted_gold_baby_axolotl", "potted_wild_axolotl", "potted_cyan_baby_axolotl"};
		for (int i = 0; i < items.length; i++) {
			server.runCommand("summon item " + (-1.0 + i * 0.7) + " -59.5 29.5 {Item:{id:\"decorative_axolotl_blocks:" + items[i]
				+ "\"},PickupDelay:32767s,NoGravity:1b,Age:-32768s}");
		}
		server.runCommand("tp @p 0.0 -60 27.6 0 20");
		context.waitTicks(20);
		context.takeScreenshot("potted_axolotl_items");
		server.runCommand("kill @e[type=item]");
	}

	private static void useItem(ClientGameTestContext context, TestServerContext server, BlockPos pos, String item) {
		server.runCommand("tp @p " + (pos.getX() + 0.5) + " -60 " + (pos.getZ() - 1.5) + " 0 30");
		server.runCommand("item replace entity @p hotbar.7 with " + item);
		context.getInput().pressKey(options -> options.keyHotbarSlots[7]);
		context.waitTicks(5);
		// Low, at the pot, which is only 6 pixels high: at the middle of its front side, 38 degrees down.
		context.getInput().lookAt(0.0F, 38.0F);
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
	}

	private static void check(TestServerContext server, BlockPos pos, Axolotl.Variant variant, boolean baby) {
		BlockState state = server.computeOnServer(s -> s.overworld().getBlockState(pos));
		if (!state.is(AxolotlPots.get(variant, baby))) {
			throw new AssertionError("Expected " + AxolotlPots.name(variant, baby) + " at " + pos + ", found " + state);
		}
		if (state.getValue(PottedAxolotlBlock.FACING) != Direction.NORTH) {
			throw new AssertionError("The axolotl at " + pos + " should look at the player, north: " + state);
		}
	}

	private static void checkHeld(TestServerContext server, net.minecraft.world.item.Item item, Axolotl.Variant variant, boolean baby, String message) {
		ItemStack held = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(7).copy());
		boolean ok = held.is(item)
			&& (variant == null || held.get(DataComponents.AXOLOTL_VARIANT) == variant && AxolotlBeds.isBaby(held) == baby);
		if (!ok) {
			throw new AssertionError(message + ", found " + held + " " + held.getComponents());
		}
	}
}
