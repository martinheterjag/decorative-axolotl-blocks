package decorativeaxolotlblocks.test;

import java.util.Arrays;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * A group of client game tests, in a world of its own: noon, no weather, the HUD hidden.
 *
 * <p>All groups run by default. To run some of them, name them:
 * {@code ./gradlew runClientGameTest -Ptests=chests,beds} (see build.gradle).
 */
public abstract class AxolotlTestBase implements FabricClientGameTest {
	private final String group;

	protected AxolotlTestBase(final String group) {
		this.group = group;
	}

	@Override
	public final void runTest(final ClientGameTestContext context) {
		String selected = System.getProperty("axolotl.tests", "").trim();
		if (!selected.isEmpty() && Arrays.stream(selected.split(",")).map(String::trim).noneMatch(group::equals)) {
			return;
		}
		context.runOnClient(client -> {
			if (!client.gui.hud.isHidden()) {
				client.gui.hud.toggle();
			}
		});
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("time set noon");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule advance_weather false");
			run(context, server);
		}
	}

	protected abstract void run(ClientGameTestContext context, TestServerContext server);
}
