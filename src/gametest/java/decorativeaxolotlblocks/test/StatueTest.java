package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.StatueMaterial;
import decorativeaxolotlblocks.block.AxolotlStatueBlock;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Statues: recipes, placing and breaking. Run alone with ./gradlew runClientGameTest -Ptests=statues */
public class StatueTest extends AxolotlTestBase {
	public StatueTest() {
		super("statues");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testStatues(context, server);
	}

	/** Checks the recipes, places a statue of each metal like a player would, takes screenshots and breaks one again. */
	private static void testStatues(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -10 -60 14 10 -50 30 air");
		Map<StatueMaterial, BlockPos> origins = new EnumMap<>(StatueMaterial.class);
		origins.put(StatueMaterial.IRON, new BlockPos(-4, -60, 18));
		origins.put(StatueMaterial.GOLD, new BlockPos(0, -60, 18));
		origins.put(StatueMaterial.COPPER, new BlockPos(4, -60, 18));
		for (Map.Entry<StatueMaterial, BlockPos> entry : origins.entrySet()) {
			StatueMaterial material = entry.getKey();
			BlockPos origin = entry.getValue();
			boolean hasRecipe = server.computeOnServer(s -> s.getRecipeManager().byKey(
				ResourceKey.create(Registries.RECIPE, DecorativeAxolotlBlocks.id(material.blockName()))).isPresent());
			if (!hasRecipe) {
				throw new AssertionError("Recipe is missing for " + material.blockName());
			}
			// Stand two blocks north of the spot and place it: the statue looks north, back towards the player.
			server.runCommand("tp @p " + (origin.getX() + 0.5) + " -60 16.5 0 60");
			server.runCommand("item replace entity @p hotbar.4 with decorative_axolotl_blocks:" + material.blockName());
			context.getInput().pressKey(options -> options.keyHotbarSlots[4]);
			context.waitTicks(10);
			context.getInput().lookAt(origin.below());
			context.waitTicks(5);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			Block expected = ModBlocks.AXOLOTL_STATUES.get(material);
			for (AxolotlStatueBlock.Part part : AxolotlStatueBlock.Part.values()) {
				BlockPos pos = AxolotlStatueBlock.partPos(origin, Direction.NORTH, part);
				BlockState state = server.computeOnServer(s -> s.overworld().getBlockState(pos));
				if (!state.is(expected) || state.getValue(AxolotlStatueBlock.FACING) != Direction.NORTH
						|| state.getValue(AxolotlStatueBlock.PART) != part) {
					throw new AssertionError(material + " statue " + part + " is wrong at " + pos + ": " + state);
				}
			}
		}

		server.runCommand("tp @p -0.5 -56.5 11.5 0 22");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_statues");
		server.runCommand("tp @p 2.6 -58.2 15.6 45 25");
		context.waitTicks(20);
		context.takeScreenshot("golden_statue_head");
		// Stand on the statue's back to check that its body is solid.
		server.runCommand("tp @p 0.5 -57.0 18.5 180 30");
		context.waitTicks(20);
		double feetY = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getY());
		if (feetY < -59.0 || feetY > -58.4) {
			throw new AssertionError("Expected to stand on the statue's back, but feet are at y=" + feetY);
		}
		server.runCommand("tp @p 2.5 -58.5 20.5 135 15");
		context.waitTicks(20);
		context.takeScreenshot("golden_statue_tail");
		server.runCommand("tp @p -0.5 -58.0 15.4 0 18");
		context.waitTicks(20);
		context.takeScreenshot("golden_statue_face");

		// Removing one part removes the whole statue.
		BlockPos origin = origins.get(StatueMaterial.GOLD);
		BlockPos tail = AxolotlStatueBlock.partPos(origin, Direction.NORTH, AxolotlStatueBlock.Part.TAIL);
		server.runCommand("setblock " + tail.getX() + " " + tail.getY() + " " + tail.getZ() + " air");
		context.waitTicks(5);
		boolean gone = server.computeOnServer(s -> !s.overworld().getBlockState(origin).is(ModBlocks.AXOLOTL_STATUES.get(StatueMaterial.GOLD)));
		if (!gone) {
			throw new AssertionError("Statue origin is still there after removing a part");
		}
	}
}
