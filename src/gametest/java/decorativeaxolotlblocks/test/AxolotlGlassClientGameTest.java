package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.CaseGlass;
import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.block.AxolotlGlassBlock;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

/** Fills a vanilla stained glass block with a bucket, places every kind of axolotl glass and takes screenshots. */
public class AxolotlGlassClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("time set noon");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");

			// Clear glass: adults at z=4, babies at z=6, every other block.
			int x = -4;
			for (Axolotl.Variant variant : Axolotl.Variant.values()) {
				server.runCommand("setblock " + x + " -60 4 decorative_axolotl_blocks:" + ModBlocks.name(CaseGlass.CLEAR, variant, false) + "[facing=north]");
				server.runCommand("setblock " + x + " -60 6 decorative_axolotl_blocks:" + ModBlocks.name(CaseGlass.CLEAR, variant, true) + "[facing=north]");
				x += 2;
			}
			// One of each stained glass colour in a row at z=9.
			int i = 0;
			for (CaseGlass glass : CaseGlass.ALL) {
				Axolotl.Variant variant = Axolotl.Variant.values()[i % Axolotl.Variant.values().length];
				server.runCommand("setblock " + (i - 8) + " -60 9 decorative_axolotl_blocks:" + ModBlocks.name(glass, variant, i % 2 == 1) + "[facing=north]");
				i++;
			}
			// A plain red stained glass wall, two blocks high, with the middle bottom block to be filled.
			server.runCommand("fill -1 -60 1 1 -59 1 red_stained_glass");

			server.runCommand("tp @p 0.5 -60 -1.5 0 0");
			server.runCommand("clear @p");
			server.runCommand("item replace entity @p hotbar.0 with axolotl_bucket[axolotl/variant=blue,bucket_entity_data={Age:-24000}]");
			server.runCommand("item replace entity @p hotbar.1 with decorative_axolotl_blocks:glass_with_lucy_axolotl");
			server.runCommand("item replace entity @p hotbar.2 with decorative_axolotl_blocks:yellow_stained_glass_with_baby_gold_axolotl");
			server.runCommand("item replace entity @p hotbar.3 with decorative_axolotl_blocks:red_stained_glass_with_cyan_axolotl");
			context.waitTicks(40);

			// Fill the vanilla red stained glass block with the blue baby in the bucket.
			BlockPos target = new BlockPos(0, -60, 1);
			context.getInput().lookAt(target);
			context.waitTicks(5);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			BlockState filled = server.computeOnServer(s -> s.overworld().getBlockState(target));
			if (filled.getBlock() != ModBlocks.get(new CaseGlass(DyeColor.RED), Axolotl.Variant.BLUE, true)
					|| filled.getValue(AxolotlGlassBlock.FACING) != Direction.NORTH) {
				throw new AssertionError("Bucket did not fill the glass correctly: " + filled);
			}

			server.runCommand("tp @p 0.5 -59.5 -1.5 0 20");
			context.waitTicks(20);
			context.takeScreenshot("filled_red_glass_wall");

			context.getInput().pressKey(options -> options.keyToggleGui);
			server.runCommand("fill -1 -60 1 1 -59 1 air");
			server.runCommand("tp @p 0.5 -59.0 1.5 0 20");
			context.waitTicks(20);
			context.takeScreenshot("clear_glass");
			server.runCommand("tp @p 2.5 -59.4 2.6 0 45");
			context.waitTicks(20);
			context.takeScreenshot("adult_from_above");
			server.runCommand("tp @p 4.3 -59.9 4.5 90 10");
			context.waitTicks(20);
			context.takeScreenshot("adult_side");
			server.runCommand("fill -8 -60 4 8 -60 6 air");
			server.runCommand("tp @p 0.5 -59.0 5.0 0 15");
			context.waitTicks(20);
			context.takeScreenshot("stained_glass");
		}
	}
}
