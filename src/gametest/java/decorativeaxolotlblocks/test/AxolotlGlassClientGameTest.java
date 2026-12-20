package decorativeaxolotlblocks.test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import decorativeaxolotlblocks.CaseGlass;
import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import decorativeaxolotlblocks.StatueMaterial;
import decorativeaxolotlblocks.beds.AxolotlBeds;
import decorativeaxolotlblocks.clothing.AxolotlClothing;
import decorativeaxolotlblocks.cushions.AxolotlCushion;
import decorativeaxolotlblocks.cushions.AxolotlCushions;
import decorativeaxolotlblocks.clothing.ClothingPiece;
import decorativeaxolotlblocks.heads.AxolotlHeadBlocks;
import decorativeaxolotlblocks.vehicle.AxolotlMinecart;
import decorativeaxolotlblocks.vehicle.AxolotlVehicles;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.component.DataComponents;

import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.block.AxolotlGlassBlock;
import decorativeaxolotlblocks.block.AxolotlStatueBlock;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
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

			testStatues(context, server);
			testVehicles(context, server);
		}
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

	/** Turns a vanilla minecart and boat into axolotl ones with buckets, then shows every colour. */
	private static void testVehicles(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		server.runCommand("kill @e[type=!player]");
		convert(context, server, "minecraft:minecart", new BlockPos(0, -60, 28), "blue", AxolotlVehicles.MINECARTS.get(Axolotl.Variant.BLUE));
		convert(context, server, "minecraft:oak_boat", new BlockPos(4, -60, 28), "gold", AxolotlVehicles.BOATS.get(Axolotl.Variant.GOLD));
		server.runCommand("kill @e[type=!player]");

		Axolotl.Variant[] variants = Axolotl.Variant.values();
		for (int i = 0; i < variants.length; i++) {
			int x = -8 + i * 4;
			String name = variants[i].getSerializedName();
			server.runCommand("summon decorative_axolotl_blocks:" + name + "_axolotl_minecart " + (x + 0.5) + " -60 32.5 {Rotation:[90f,0f]}");
			server.runCommand("summon decorative_axolotl_blocks:" + name + "_axolotl_boat " + (x + 0.5) + " -60 37.5 {Rotation:[90f,0f]}");
		}
		server.runCommand("tp @p 0.5 -55.5 25.5 0 30");
		context.waitTicks(40);
		context.takeScreenshot("axolotl_vehicles");
		server.runCommand("tp @p -1.5 -58.6 30.0 -30 25");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_minecart");
		server.runCommand("tp @p -1.5 -58.4 35.0 -30 25");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_boat");
		// The other side, to check that the flat tail and gills are drawn from both sides.
		server.runCommand("tp @p 2.5 -58.4 40.5 150 25");
		context.waitTicks(20);
		context.takeScreenshot("axolotl_vehicles_other_side");

		testMinecartHeading(context, server);
		testClothing(context, server);
		testHeadBlocks(context, server);
		testBeds(context, server);
		testCushions(context, server);
		testHeadStairsAndSlabs(context, server);
	}

	/** Summons a vanilla vehicle, uses a bucket of axolotl on it like a player would and checks what it became. */
	private static void convert(ClientGameTestContext context, TestServerContext server, String vanillaType, BlockPos pos, String variant,
			EntityType<?> expected) {
		convert(context, server, vanillaType, pos, variant, expected, Items.WATER_BUCKET);
	}

	private static void convert(ClientGameTestContext context, TestServerContext server, String vanillaType, BlockPos pos, String variant,
			EntityType<?> expected, Item leftBucket) {
		if (!vanillaType.equals("minecraft:cushion")) {
			server.runCommand("summon " + vanillaType + " " + (pos.getX() + 0.5) + " " + pos.getY() + " " + (pos.getZ() + 0.5));
		}
		server.runCommand("tp @p " + (pos.getX() + 0.5) + " -60 " + (pos.getZ() - 1.5) + " 0 30");
		server.runCommand("item replace entity @p hotbar.5 with minecraft:axolotl_bucket[minecraft:axolotl/variant=\"" + variant + "\"]");
		context.getInput().pressKey(options -> options.keyHotbarSlots[5]);
		context.waitTicks(10);
		context.getInput().lookAt(pos);
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		AABB area = new AABB(pos).inflate(1.5);
		long converted = server.computeOnServer(s -> s.overworld().getEntitiesOfClass(Entity.class, area).stream()
			.filter(e -> e.getType() == expected).count());
		long vanilla = server.computeOnServer(s -> s.overworld().getEntitiesOfClass(Entity.class, area).stream()
			.filter(e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals(vanillaType)).count());
		boolean waterBucket = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(5).is(leftBucket));
		if (converted != 1 || vanilla != 0 || !waterBucket) {
			throw new AssertionError(vanillaType + " was not converted to " + expected + ": converted=" + converted + ", vanilla=" + vanilla
				+ ", water bucket=" + waterBucket);
		}
	}

	/** Rolls an axolotl minecart east and then west along a rail; the axolotl must look the way it goes. */
	private static void testMinecartHeading(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("kill @e[type=!player]");
		server.runCommand("fill -14 -60 24 14 -50 44 air");
		server.runCommand("fill -12 -60 42 12 -60 42 rail");
		server.runCommand("summon decorative_axolotl_blocks:lucy_axolotl_minecart -9.5 -60 42.5 {Motion:[0.5d,0d,0d]}");
		checkHeadingAndShow(context, server, 1.0, "axolotl_minecart_east");
		server.runCommand("execute as @e[type=decorative_axolotl_blocks:lucy_axolotl_minecart] run data merge entity @s {Motion:[-0.5d,0d,0d]}");
		checkHeadingAndShow(context, server, -1.0, "axolotl_minecart_west");
	}

	private static void checkHeadingAndShow(ClientGameTestContext context, TestServerContext server, double expectedX, String screenshot) {
		context.waitTicks(30);
		double[] state = server.computeOnServer(s -> {
			AxolotlMinecart cart = s.overworld().getEntitiesOfClass(AxolotlMinecart.class, new AABB(-14, -62, 40, 14, -55, 45)).getFirst();
			return new double[] {cart.getX(), Math.cos(cart.heading())};
		});
		if (state[1] * expectedX < 0.9) {
			throw new AssertionError("Minecart heading points the wrong way: cos(heading)=" + state[1] + ", expected sign " + expectedX);
		}
		// Look at the minecart from the south side, looking north, so east is to the right of the picture.
		server.runCommand("tp @p " + state[0] + " -59.0 45.5 180 25");
		context.waitTicks(10);
		context.takeScreenshot(screenshot);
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

	private static ItemStack craft(TestServerContext server, int width, int height, List<ItemStack> items) {
		return server.computeOnServer(s -> {
			CraftingInput input = CraftingInput.of(width, height, items);
			return s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, s.overworld())
				.map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
		});
	}
}
