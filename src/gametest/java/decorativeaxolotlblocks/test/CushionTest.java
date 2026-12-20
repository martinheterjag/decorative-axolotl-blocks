package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.cushions.AxolotlCushion;
import decorativeaxolotlblocks.cushions.AxolotlCushions;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Axolotl cushions. Run alone with ./gradlew runClientGameTest -Ptests=cushions */
public class CushionTest extends AxolotlTestBase {
	public CushionTest() {
		super("cushions");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testCushions(context, server);
	}

	/** Turns a vanilla cushion into an axolotl cushion with a bucket, sits on it and shows every colour. */
	private static void testCushions(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		server.runCommand("clear @p");
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		// The first one the way a player would do it: a bucket on a red vanilla cushion.
		server.runCommand("summon minecraft:cushion -5.5 -60 30.5 {color:\"red\",Rotation:[0f,0f]}");
		convert(context, server, "minecraft:cushion", new BlockPos(-6, -60, 30), variants[0].getSerializedName(), AxolotlCushions.TYPES.get(variants[0]),
			Items.BUCKET);
		for (int i = 1; i < variants.length; i++) {
			server.runCommand("summon decorative_axolotl_blocks:" + AxolotlCushions.name(variants[i]) + " " + (-5.5 + i * 3) + " -60 30.5 {Rotation:[0f,0f]}");
		}
		// Sit on the gold one with an empty hand.
		server.runCommand("clear @p");
		server.runCommand("tp @p 0.5 -60 28.5 0 30");
		context.waitTicks(5);
		context.getInput().lookAt(new BlockPos(0, -60, 30));
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		boolean sitting = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getVehicle() instanceof AxolotlCushion);
		if (!sitting) {
			throw new AssertionError("Using an axolotl cushion should sit you on it");
		}
		server.runCommand("ride @p dismount");
		server.runCommand("tp @p 0.5 -58.6 26.5 0 25");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_cushions");
		server.runCommand("tp @p -3.2 -59.0 28.6 -35 35");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_cushions_close");
		server.runCommand("tp @p 1.5 -59.0 33.5 160 30");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_cushions_back");

		server.runCommand("tp @p -4.0 -59.2 29.0 -20 40");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_cushion_lucy");

		// Item models, as items lying on the ground.
		server.runCommand("kill @e[type=!player]");
		String[] icons = {"lucy_axolotl_bed", "gold_baby_axolotl_bed", "lucy_axolotl_cushion", "wild_axolotl_cushion", "gold_axolotl_cushion",
			"cyan_axolotl_cushion", "blue_axolotl_cushion"};
		for (int i = 0; i < icons.length; i++) {
			server.runCommand("summon item " + (-2.5 + i) + " -60 30.5 {Item:{id:\"decorative_axolotl_blocks:" + icons[i] + "\"},PickupDelay:32767s,NoGravity:1b}");
		}
		server.runCommand("tp @p 0.5 -58.8 28.0 0 35");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_item_icons");
	}
}
