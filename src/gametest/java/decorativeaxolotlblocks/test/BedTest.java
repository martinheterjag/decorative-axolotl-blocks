package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.beds.AxolotlBeds;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Axolotl beds. Run alone with ./gradlew runClientGameTest -Ptests=beds */
public class BedTest extends AxolotlTestBase {
	public BedTest() {
		super("beds");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testBeds(context, server);
	}

	/** Empties buckets with a grown-up and a baby axolotl on vanilla beds, then shows every axolotl bed. */
	private static void testBeds(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		String[] vanilla = {"red", "lime", "black", "orange", "purple"};
		for (int i = 0; i < 1; i++) {
			for (int row = 0; row < 2; row++) {
				int x = -6 + i * 3;
				int z = 30 + row * 4;
				String bed = "minecraft:" + vanilla[row] + "_bed";
				server.runCommand("setblock " + x + " -60 " + z + " " + bed + "[facing=south,part=head]");
				server.runCommand("setblock " + x + " -60 " + (z - 1) + " " + bed + "[facing=south,part=foot]");
			}
		}
		// Two beds the way a player would do it: right-click the foot of the bed with a bucket.
		pourOnBed(context, server, new BlockPos(-6, -60, 29), "lucy", false);
		pourOnBed(context, server, new BlockPos(-6, -60, 33), "lucy", true);
		for (int i = 1; i < variants.length; i++) {
			for (boolean baby : new boolean[] {false, true}) {
				int x = -6 + i * 3;
				int z = baby ? 34 : 30;
				String bed = "decorative_axolotl_blocks:" + AxolotlBeds.name(variants[i], baby);
				server.runCommand("setblock " + x + " -60 " + z + " " + bed + "[facing=south,part=head]");
				server.runCommand("setblock " + x + " -60 " + (z - 1) + " " + bed + "[facing=south,part=foot]");
			}
		}
		server.runCommand("clear @p");
		server.runCommand("tp @p 0.5 -57.0 24.5 0 35");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_beds");
		server.runCommand("tp @p -5.5 -57.2 29.6 0 85");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_bed_close");
		server.runCommand("tp @p -5.5 -57.2 33.6 0 85");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_baby_bed_close");
		server.runCommand("tp @p 4.0 -58.5 37.5 150 25");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_beds_back");
	}

	/** Uses a bucket of axolotl on a vanilla bed and checks both halves turned into the right axolotl bed. */
	private static void pourOnBed(ClientGameTestContext context, TestServerContext server, BlockPos foot, String variant, boolean baby) {
		server.runCommand("tp @p " + (foot.getX() + 0.5) + " -60 " + (foot.getZ() - 1.5) + " 0 30");
		server.runCommand("item replace entity @p hotbar.6 with minecraft:axolotl_bucket[minecraft:axolotl/variant=\"" + variant + "\""
			+ (baby ? ",minecraft:bucket_entity_data={Age:-24000}" : "") + "]");
		context.getInput().pressKey(options -> options.keyHotbarSlots[6]);
		context.waitTicks(10);
		context.getInput().lookAt(foot);
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		Block expected = AxolotlBeds.bed(Axolotl.Variant.valueOf(variant.toUpperCase(java.util.Locale.ROOT)), baby);
		Block footBlock = server.computeOnServer(s -> s.overworld().getBlockState(foot).getBlock());
		Block headBlock = server.computeOnServer(s -> s.overworld().getBlockState(foot.south()).getBlock());
		boolean emptyBucket = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(6).is(Items.BUCKET));
		if (footBlock != expected || headBlock != expected || !emptyBucket) {
			throw new AssertionError("Bed was not turned into " + expected + ": foot=" + footBlock + ", head=" + headBlock + ", empty bucket=" + emptyBucket);
		}
	}
}
