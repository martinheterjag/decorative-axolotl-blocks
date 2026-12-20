package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.chests.AxolotlChests;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Axolotl chests. Run alone with ./gradlew runClientGameTest -Ptests=chests */
public class ChestTest extends AxolotlTestBase {
	public ChestTest() {
		super("chests");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testChests(context, server);
	}

	/**
	 * Sneaks and empties buckets on a single chest and on one half of a double chest, checks nothing
	 * was lost, checks a bucket without sneaking still opens a chest, and shows the chests open and closed.
	 */
	private static void testChests(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		server.runCommand("clear @p");
		BlockPos single = new BlockPos(-6, -60, 30);
		// A double chest facing north: its left half's partner is to the east.
		BlockPos left = new BlockPos(-1, -60, 30);
		BlockPos right = new BlockPos(0, -60, 30);
		server.runCommand("setblock -6 -60 30 chest[facing=north]{Items:[{Slot:0b,id:\"minecraft:diamond\",count:5},{Slot:26b,id:\"minecraft:apple\",count:3}]}");
		server.runCommand("setblock -1 -60 30 chest[facing=north,type=left]");
		server.runCommand("setblock 0 -60 30 chest[facing=north,type=right]");
		server.runCommand("item replace block -1 -60 30 container.1 with minecraft:gold_ingot 7");
		server.runCommand("item replace block 0 -60 30 container.2 with minecraft:emerald 9");
		context.waitTicks(5);

		// A bucket without sneaking opens the chest as usual.
		useBucket(context, server, single, "gold", false);
		boolean stillChest = server.computeOnServer(s -> s.overworld().getBlockState(single).is(net.minecraft.world.level.block.Blocks.CHEST));
		boolean menuOpen = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().containerMenu instanceof net.minecraft.world.inventory.ChestMenu);
		if (!stillChest || !menuOpen) {
			throw new AssertionError("A bucket used without sneaking should open the chest: chest=" + stillChest + ", menu open=" + menuOpen);
		}
		server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().closeContainer());
		context.waitTicks(5);

		useBucket(context, server, single, "gold", true);
		checkAxolotlChest(server, single, Axolotl.Variant.GOLD, 0, Items.DIAMOND, 5);
		checkAxolotlChest(server, single, Axolotl.Variant.GOLD, 26, Items.APPLE, 3);
		useBucket(context, server, right, "lucy", true);
		checkAxolotlChest(server, right, Axolotl.Variant.LUCY, 2, Items.EMERALD, 9);
		net.minecraft.world.level.block.state.BlockState other = server.computeOnServer(s -> s.overworld().getBlockState(left));
		ItemStack gold = server.computeOnServer(s -> s.overworld().getBlockEntity(left) instanceof net.minecraft.world.Container c ? c.getItem(1).copy() : ItemStack.EMPTY);
		long dropped = server.computeOnServer(s -> (long) s.overworld().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(single).inflate(10)).size());
		if (!other.is(net.minecraft.world.level.block.Blocks.CHEST) || other.getValue(net.minecraft.world.level.block.ChestBlock.TYPE)
				!= net.minecraft.world.level.block.state.properties.ChestType.SINGLE || !gold.is(Items.GOLD_INGOT) || gold.getCount() != 7 || dropped != 0) {
			throw new AssertionError("The other half should be a single chest with its gold: " + other + ", " + gold + ", dropped items: " + dropped);
		}

		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (int i = 0; i < variants.length; i++) {
			server.runCommand("setblock " + (-6 + i * 3) + " -60 34 decorative_axolotl_blocks:" + variants[i].getSerializedName() + "_axolotl_chest[facing=north]");
		}
		server.runCommand("clear @p");
		server.runCommand("tp @p 0.5 -58.5 25.5 0 25");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_chests");
		server.runCommand("tp @p 2.0 -58.5 38.5 160 25");
		context.waitTicks(10);
		context.takeScreenshot("axolotl_chests_back_closed");
		// Open the mouths, as if someone were looking inside.
		server.runOnServer(s -> {
			for (int i = 0; i < variants.length; i++) {
				BlockPos pos = new BlockPos(-6 + i * 3, -60, 34);
				s.overworld().blockEvent(pos, s.overworld().getBlockState(pos).getBlock(), 1, 1);
			}
		});
		server.runCommand("tp @p -3.5 -58.8 31.0 -30 25");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_chests_open");
		// From the front, larger, for the README and the website.
		server.runCommand("tp @p 0.5 -59.6 28.5 0 24");
		context.waitTicks(10);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_chests_open_front").withSize(1920, 1080));
		server.runCommand("tp @p 2.0 -58.5 38.5 160 25");
		context.waitTicks(10);
		context.takeScreenshot("axolotl_chests_back");
		server.runCommand("tp @p -9.5 -58.8 34.5 -90 20");
		context.waitTicks(10);
		context.takeScreenshot("axolotl_chests_side_open");

		// The chest's menu, with all 54 slots.
		server.runCommand("tp @p -5.5 -60 32.5 180 30");
		context.waitTicks(5);
		context.getInput().lookAt(new BlockPos(-6, -60, 34));
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		context.takeScreenshot("axolotl_chest_menu");
		server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().closeContainer());
		context.waitTicks(5);
	}

	private static void useBucket(ClientGameTestContext context, TestServerContext server, BlockPos pos, String variant, boolean sneak) {
		server.runCommand("tp @p " + (pos.getX() + 0.5) + " -60 " + (pos.getZ() - 1.5) + " 0 30");
		server.runCommand("item replace entity @p hotbar.7 with minecraft:axolotl_bucket[minecraft:axolotl/variant=\"" + variant + "\"]");
		context.getInput().pressKey(options -> options.keyHotbarSlots[7]);
		context.waitTicks(5);
		context.getInput().lookAt(pos);
		if (sneak) {
			context.getInput().holdKey(options -> options.keyShift);
		}
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		if (sneak) {
			context.getInput().releaseKey(options -> options.keyShift);
			context.waitTicks(5);
		}
	}

	private static void checkAxolotlChest(TestServerContext server, BlockPos pos, Axolotl.Variant variant, int slot, Item item, int count) {
		boolean right = server.computeOnServer(s -> s.overworld().getBlockState(pos).is(AxolotlChests.BLOCKS.get(variant)));
		int size = server.computeOnServer(s -> s.overworld().getBlockEntity(pos) instanceof net.minecraft.world.Container c ? c.getContainerSize() : 0);
		ItemStack stack = server.computeOnServer(s -> s.overworld().getBlockEntity(pos) instanceof net.minecraft.world.Container c ? c.getItem(slot).copy() : ItemStack.EMPTY);
		boolean bucket = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(7).is(Items.BUCKET));
		if (!right || size != 54 || !stack.is(item) || stack.getCount() != count || !bucket) {
			throw new AssertionError("Expected a " + variant + " axolotl chest with " + count + " " + item + " in slot " + slot + ": block ok=" + right
				+ ", size=" + size + ", slot=" + stack + ", empty bucket=" + bucket);
		}
	}
}
