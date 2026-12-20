package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.clothing.AxolotlClothing;
import decorativeaxolotlblocks.clothing.ClothingPiece;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Axolotl clothing. Run alone with ./gradlew runClientGameTest -Ptests=clothing */
public class ClothingTest extends AxolotlTestBase {
	public ClothingTest() {
		super("clothing");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testClothing(context, server);
	}

	/** Crafts every piece of clothing in another colour, checks the set bonus and shows armour stands in each colour. */
	private static void testClothing(ClientGameTestContext context, TestServerContext server) {
		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (ClothingPiece piece : ClothingPiece.values()) {
			Axolotl.Variant variant = variants[piece.ordinal() % variants.length];
			Item crafted = server.computeOnServer(s -> {
				ItemStack bucket = new ItemStack(Items.AXOLOTL_BUCKET);
				bucket.set(DataComponents.AXOLOTL_VARIANT, variant);
				CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(piece.leather()), bucket));
				return s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, s.overworld())
					.map(recipe -> recipe.value().assemble(input).getItem()).orElse(Items.AIR);
			});
			if (crafted != AxolotlClothing.item(piece, variant)) {
				throw new AssertionError("Crafting " + piece + " with a " + variant + " axolotl gave " + crafted);
			}
		}

		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		for (ClothingPiece piece : ClothingPiece.values()) {
			String slot = switch (piece) {
				case HOOD -> "head";
				case SWEATER -> "chest";
				case PANTS -> "legs";
				case SLIPPERS -> "feet";
			};
			server.runCommand("item replace entity @p armor." + slot + " with decorative_axolotl_blocks:cyan_axolotl_" + piece.getSerializedName());
		}
		context.waitTicks(45);
		double oxygen = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getAttributeValue(Attributes.OXYGEN_BONUS));
		if (oxygen < 3.0) {
			throw new AssertionError("Full axolotl clothing should give an oxygen bonus of 3, got " + oxygen);
		}
		server.runCommand("item replace entity @p armor.head with air");
		context.waitTicks(25);
		double without = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getAttributeValue(Attributes.OXYGEN_BONUS));
		if (without >= 3.0) {
			throw new AssertionError("The oxygen bonus should go away without the hood, got " + without);
		}
		server.runCommand("clear @p");

		for (int i = 0; i < variants.length; i++) {
			String name = variants[i].getSerializedName();
			String tag = "clothes_" + name;
			server.runCommand("summon armor_stand " + (-6 + i * 3 + 0.5) + " -60 32.5 {Rotation:[180f,0f],ShowArms:1b,Tags:[\"" + tag + "\"]}");
			for (ClothingPiece piece : ClothingPiece.values()) {
				String slot = switch (piece) {
					case HOOD -> "head";
					case SWEATER -> "chest";
					case PANTS -> "legs";
					case SLIPPERS -> "feet";
				};
				server.runCommand("item replace entity @e[tag=" + tag + "] armor." + slot + " with decorative_axolotl_blocks:" + name + "_axolotl_"
					+ piece.getSerializedName());
			}
		}
		server.runCommand("tp @p 0.5 -59.2 27.0 0 10");
		context.waitTicks(30);
		context.takeScreenshot("axolotl_clothing");
		server.runCommand("tp @p -3.2 -59.3 30.2 -20 15");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_clothing_close");
		server.runCommand("tp @p -0.5 -59.3 35.0 160 15");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_clothing_back");
		// From the side, to see the pants' tail.
		server.runCommand("tp @p 3.0 -59.2 32.5 90 10");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_clothing_side");
	}
}
