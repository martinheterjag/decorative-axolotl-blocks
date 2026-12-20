package decorativeaxolotlblocks.test;

import decorativeaxolotlblocks.vehicle.AxolotlMinecart;
import decorativeaxolotlblocks.vehicle.AxolotlVehicles;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.phys.AABB;

import static decorativeaxolotlblocks.test.TestHelpers.*;

/** Axolotl minecarts and boats. Run alone with ./gradlew runClientGameTest -Ptests=vehicles */
public class VehicleTest extends AxolotlTestBase {
	public VehicleTest() {
		super("vehicles");
	}

	@Override
	protected void run(ClientGameTestContext context, TestServerContext server) {
		testVehicles(context, server);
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
}
