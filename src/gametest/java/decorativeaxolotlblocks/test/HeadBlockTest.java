package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Axolotl head blocks, stairs and slabs. Run alone with ./gradlew runClientGameTest -Ptests=heads */
public class HeadBlockTest extends AxolotlTestBase {
	public HeadBlockTest() {
		super("heads");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testHeadBlocks(context, server);
		testHeadStairsAndSlabs(context, server);
	}

	/** Crafts head blocks from wool and a bucket, then shows one of each colour and a small wall of them. */
	private static void testHeadBlocks(ClientGameTestContext context, TestServerContext server) {
		ItemStack crafted = server.computeOnServer(s -> {
			ItemStack bucket = new ItemStack(Items.AXOLOTL_BUCKET);
			bucket.set(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.CYAN);
			List<ItemStack> grid = new java.util.ArrayList<>();
			for (int slot = 0; slot < 9; slot++) {
				grid.add(slot == 4 ? bucket : new ItemStack(Items.WOOL.white()));
			}
			CraftingInput input = CraftingInput.of(3, 3, grid);
			return s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, s.overworld())
				.map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
		});
		if (crafted.getItem() != AxolotlHeadBlocks.BLOCKS.get(Axolotl.Variant.CYAN).asItem() || crafted.getCount() != 8) {
			throw new AssertionError("Crafting head blocks with a cyan axolotl gave " + crafted);
		}

		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (int i = 0; i < variants.length; i++) {
			String id = "decorative_axolotl_blocks:" + AxolotlHeadBlocks.name(variants[i]);
			server.runCommand("setblock " + (-6 + i * 3) + " -60 30 " + id + "[facing=north]");
			// A small wall of each colour behind it.
			server.runCommand("fill " + (-7 + i * 3) + " -60 36 " + (-6 + i * 3) + " -59 36 " + id + "[facing=north]");
		}
		server.runCommand("tp @p 0.5 -59.0 25.5 0 15");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_head_blocks");
		server.runCommand("tp @p -4.0 -59.0 27.5 -35 20");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_head_blocks_close");
	}

	/** Crafts head stairs and slabs, then shows every shape and both halves. */
	private static void testHeadStairsAndSlabs(ClientGameTestContext context, TestServerContext server) {
		Axolotl.Variant gold = Axolotl.Variant.GOLD;
		ItemStack head = new ItemStack(AxolotlHeadBlocks.BLOCKS.get(gold));
		ItemStack none = ItemStack.EMPTY;
		ItemStack stairs = craft(server, 3, 3, List.of(head, none, none, head, head, none, head, head, head));
		ItemStack slabs = craft(server, 3, 1, List.of(head, head, head));
		ItemStack back = craft(server, 1, 2, List.of(new ItemStack(AxolotlHeadBlocks.SLABS.get(gold)), new ItemStack(AxolotlHeadBlocks.SLABS.get(gold))));
		if (stairs.getItem() != AxolotlHeadBlocks.STAIRS.get(gold).asItem() || stairs.getCount() != 4
				|| slabs.getItem() != AxolotlHeadBlocks.SLABS.get(gold).asItem() || slabs.getCount() != 6
				|| back.getItem() != head.getItem()) {
			throw new AssertionError("Head stairs and slab recipes gave " + stairs + ", " + slabs + ", " + back);
		}

		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (int i = 0; i < variants.length; i++) {
			int x = -6 + i * 3;
			String id = "decorative_axolotl_blocks:" + variants[i].getSerializedName() + "_axolotl_head_";
			server.runCommand("setblock " + x + " -60 30 " + id + "stairs[facing=south]");
			server.runCommand("setblock " + x + " -60 34 " + id + "slab[facing=north,type=bottom]");
			server.runCommand("setblock " + x + " -59 36 " + id + "slab[facing=north,type=top]");
			server.runCommand("setblock " + x + " -60 38 " + id + "slab[facing=north,type=double]");
		}
		// Every stair shape, both halves, in gold, on its own so neighbours don't change the shape.
		String[] shapes = {"straight", "inner_left", "inner_right", "outer_left", "outer_right"};
		for (int i = 0; i < shapes.length; i++) {
			String id = "decorative_axolotl_blocks:gold_axolotl_head_stairs[facing=south,shape=" + shapes[i];
			server.runCommand("setblock " + (-6 + i * 3) + " -60 42 " + id + ",half=bottom]");
			server.runCommand("setblock " + (-6 + i * 3) + " -58 42 " + id + ",half=top]");
		}
		server.runCommand("tp @p 0.5 -57.5 25.5 0 25");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_head_stairs_slabs");
		server.runCommand("tp @p -3.5 -58.5 31.5 -30 25");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_head_slabs_close");
		server.runCommand("fill -14 -60 29 14 -50 39 air");
		server.runCommand("tp @p 0.5 -57.0 36.5 0 25");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_head_stair_shapes");
		server.runCommand("tp @p 8.5 -56.5 47.5 135 30");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_head_stair_shapes_back");
	}
}
