package decorativeaxolotlblocks.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

/**
 * Not a check but a picture: the pink axolotl head block alone, from above at an angle, in front of
 * lime concrete that tools/MakeIcon.java makes transparent. That gives the mod's icon.
 */
public class IconTest extends AxolotlTestBase {
	public IconTest() {
		super("icon");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		server.runCommand("gamemode spectator @p");
		server.runCommand("effect give @p night_vision infinite 0 true");
		server.runCommand("fill -12 -57 -12 12 -25 12 lime_concrete hollow");
		server.runCommand("setblock 0 -41 0 decorative_axolotl_blocks:lucy_axolotl_head_block[facing=north]");
		// Zoomed in a little, so the block looks almost as in an inventory.
		server.runCommand("tp @p -3.17 -39.12 -3.17 -45 30");
		context.runOnClient(client -> client.options.fov().set(30));
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_icon").withSize(1024, 1024));
		context.runOnClient(client -> client.options.fov().set(70));
		server.runCommand("gamemode creative @p");
	}
}
