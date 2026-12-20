package decorativeaxolotlblocks.test;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.AABB;

/** Steps shared by several tests. */
final class TestHelpers {
	private TestHelpers() {
	}

	/** Summons a vanilla vehicle, uses a bucket of axolotl on it like a player would and checks what it became. */
	static void convert(ClientGameTestContext context, TestServerContext server, String vanillaType, BlockPos pos, String variant,
			EntityType<?> expected) {
		convert(context, server, vanillaType, pos, variant, expected, Items.WATER_BUCKET);
	}

	static void convert(ClientGameTestContext context, TestServerContext server, String vanillaType, BlockPos pos, String variant,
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

	static ItemStack craft(TestServerContext server, int width, int height, List<ItemStack> items) {
		return server.computeOnServer(s -> {
			CraftingInput input = CraftingInput.of(width, height, items);
			return s.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, s.overworld())
				.map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
		});
	}
}
