package decorativeaxolotlblocks.test;

import java.util.List;

import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.StatueMaterial;
import decorativeaxolotlblocks.dimension.AxolotlDimension;
import decorativeaxolotlblocks.dimension.AxolotlDragon;
import decorativeaxolotlblocks.dimension.AxolotlDragons;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Axolotl Dragon: one comes to a player in the Axolotl Dimension, flies about in peace without
 * hurting anyone or breaking anything, turns on the player who hits it, and dies in a burst of
 * rainbow rays, leaving a golden axolotl statue.
 */
public class DragonTest extends AxolotlTestBase {
	private static final String IN_DIMENSION = "execute in decorative_axolotl_blocks:axolotl_dimension run ";

	public DragonTest() {
		super("dragon");
	}

	@Override
	protected void run(final ClientGameTestContext context, final TestServerContext server) {
		// Into the Axolotl Dimension, standing on a stone platform high above the land.
		server.runCommand(IN_DIMENSION + "fill -3 140 -3 3 140 3 decorative_axolotl_blocks:axolotl_chiseled_stone");
		server.runCommand(IN_DIMENSION + "tp @a 0.5 141 0.5");
		server.runCommand("gamemode survival @a");
		server.runCommand("effect give @a minecraft:resistance 1000 4 true");
		server.runCommand("effect give @a minecraft:regeneration 1000 4 true");

		AxolotlDragon dragon = null;
		for (int t = 0; t < 600 && dragon == null; t += 20) {
			context.waitTicks(20);
			dragon = server.computeOnServer(s -> nearestDragon(s));
		}
		if (dragon == null) {
			throw new AssertionError("An Axolotl Dragon should come to a player in the Axolotl Dimension");
		}
		final AxolotlDragon theDragon = dragon;
		System.out.println("[DragonTest] Dragon at " + dragon.position() + ", type " + dragon.getType());
		if (dragon.getType() != AxolotlDragons.TYPE || dragon.isAngry()) {
			throw new AssertionError("The dragon should be an Axolotl Dragon and calm, is " + dragon.getType() + ", angry " + dragon.isAngry());
		}

		// Calm: flying through blocks breaks none, and it does not hurt the player in its path.
		server.runCommand("effect clear @a minecraft:regeneration");
		server.runCommand("effect clear @a minecraft:resistance");
		for (int i = 0; i < 40; i++) {
			server.runOnServer(s -> {
				Vec3 head = theDragon.head.position();
				ServerLevel level = s.getLevel(AxolotlDimension.LEVEL);
				level.setBlockAndUpdate(BlockPos.containing(theDragon.position()), Blocks.GLASS.defaultBlockState());
				player(s).teleportTo(level, head.x, head.y - 0.5, head.z, java.util.Set.of(), 0.0F, 0.0F, false);
			});
			context.waitTicks(1);
		}
		float health = server.computeOnServer(s -> player(s).getHealth());
		int glass = server.computeOnServer(s -> countGlassAlong(s.getLevel(AxolotlDimension.LEVEL)));
		System.out.println("[DragonTest] Player health after riding the calm dragon's head: " + health + ", glass left: " + glass);
		if (health < 20.0F) {
			throw new AssertionError("A calm Axolotl Dragon should not hurt the player, health " + health);
		}
		if (glass < 20) {
			throw new AssertionError("A calm Axolotl Dragon should fly through blocks without breaking them, glass left " + glass);
		}
		server.runCommand(IN_DIMENSION + "tp @a 0.5 141 0.5");
		server.runCommand("effect give @a minecraft:resistance 1000 3 true");
		server.runCommand("effect give @a minecraft:regeneration 1000 4 true");

		// Pictures of it in flight, glittering, from a spectator just behind and above.
		server.runCommand("gamemode spectator @a");
		for (int shot = 0; shot < 3; shot++) {
			// Two from ahead and above, then a close look at the head.
			double distance = shot < 2 ? 22.0 : 16.0;
			double height = shot < 2 ? 10.0 : 3.0;
			server.runOnServer(s -> {
				Vec3 at = shot0(theDragon, distance);
				Vec3 eye = theDragon.position().add(Math.sin(Math.toRadians(theDragon.getYRot())) * distance, height,
					-Math.cos(Math.toRadians(theDragon.getYRot())) * distance);
				lookFrom(s, eye, at);
			});
			context.waitTicks(3);
			context.takeScreenshot(TestScreenshotOptions.of("axolotl_dragon_" + shot).withSize(1920, 1080));
			context.waitTicks(40);
		}

		// Hit by the player: it turns angry and goes for them.
		server.runCommand(IN_DIMENSION + "tp @a 0.5 141 0.5");
		server.runCommand("gamemode survival @a");
		hitAsPlayer(server, theDragon, 4.0F);
		context.waitTicks(5);
		if (theDragon.isRemoved() || !server.computeOnServer(s -> theDragon.isAngry())) {
			throw new AssertionError("The dragon should turn angry when a player hits it");
		}
		boolean hurt = false;
		for (int t = 0; t < 2400 && !hurt; t += 10) {
			context.waitTicks(10);
			hurt = server.computeOnServer(s -> player(s).getLastHurtByMob() == theDragon);
		}
		System.out.println("[DragonTest] Angry dragon hurt the player: " + hurt);
		if (!hurt) {
			throw new AssertionError("An angry Axolotl Dragon should attack the player who hit it");
		}

		// Killed: it comes down and bursts into rainbow rays, and leaves a golden statue.
		server.runCommand("gamemode spectator @a");
		hitAsPlayer(server, theDragon, 5000.0F);
		boolean dying = false;
		for (int t = 0; t < 600 && !dying; t += 5) {
			context.waitTicks(5);
			dying = server.computeOnServer(s -> theDragon.dragonDeathTime > 120);
		}
		if (!dying) {
			throw new AssertionError("The dragon should die after a killing blow");
		}
		server.runOnServer(s -> lookFrom(s, theDragon.position().add(24.0, 8.0, 24.0), theDragon.position()));
		context.waitTicks(10);
		context.takeScreenshot(TestScreenshotOptions.of("axolotl_dragon_dying").withSize(1920, 1080));
		Vec3 deathPlace = server.computeOnServer(s -> theDragon.position());
		for (int t = 0; t < 200 && !server.computeOnServer(s -> theDragon.isRemoved()); t += 10) {
			context.waitTicks(10);
		}
		List<ItemEntity> drops = server.computeOnServer(s -> s.getLevel(AxolotlDimension.LEVEL).getEntitiesOfClass(ItemEntity.class,
			new AABB(BlockPos.containing(deathPlace)).inflate(16.0), e -> e.getItem().is(ModBlocks.AXOLOTL_STATUES.get(StatueMaterial.GOLD).asItem())));
		if (drops.isEmpty()) {
			throw new AssertionError("The dragon should leave a golden axolotl statue where it died, " + deathPlace);
		}
	}

	/** What to look at: the whole dragon from afar, its head from close by. */
	private static Vec3 shot0(AxolotlDragon dragon, double distance) {
		return distance > 20.0 ? dragon.position() : dragon.head.position();
	}

	private static void hitAsPlayer(TestServerContext server, AxolotlDragon dragon, float damage) {
		server.runOnServer(s -> {
			ServerLevel level = s.getLevel(AxolotlDimension.LEVEL);
			dragon.hurtServer(level, level.damageSources().playerAttack(player(s)), damage);
		});
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static AxolotlDragon nearestDragon(MinecraftServer server) {
		ServerLevel level = server.getLevel(AxolotlDimension.LEVEL);
		List<AxolotlDragon> dragons = level.getEntitiesOfClass(AxolotlDragon.class, new AABB(BlockPos.ZERO).inflate(300.0));
		return dragons.isEmpty() ? null : dragons.getFirst();
	}

	private static int countGlassAlong(ServerLevel level) {
		int count = 0;
		for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-150, 60, -150), new BlockPos(150, 200, 150))) {
			if (level.getBlockState(pos).is(Blocks.GLASS)) {
				count++;
			}
		}
		return count;
	}

	private static void lookFrom(MinecraftServer server, Vec3 eye, Vec3 at) {
		Vec3 d = at.subtract(eye);
		float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
		float pitch = (float) Math.toDegrees(-Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
		player(server).teleportTo(server.getLevel(AxolotlDimension.LEVEL), eye.x, eye.y, eye.z, java.util.Set.of(), yaw, pitch, false);
	}
}
