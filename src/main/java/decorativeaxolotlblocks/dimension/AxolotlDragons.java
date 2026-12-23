package decorativeaxolotlblocks.dimension;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Registers the Axolotl Dragon and keeps one in the sky wherever players are in the Axolotl
 * Dimension. After one is killed, the next comes a day later.
 */
public final class AxolotlDragons {
	public static EntityType<AxolotlDragon> TYPE;
	/** How often to look for players without a dragon, in ticks. */
	private static final int CHECK_INTERVAL = 200;
	/** How far a dragon may be from a player for that player to count as having one. */
	private static final double RANGE = 256.0;
	private static final long RESPAWN_TICKS = 24000L;
	private static long lastKilled = Long.MIN_VALUE / 2;

	private AxolotlDragons() {
	}

	public static void register() {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DecorativeAxolotlBlocks.id("axolotl_dragon"));
		// The ender dragon's size and tracking range.
		TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder.of(AxolotlDragon::create, MobCategory.MONSTER)
			.fireImmune().sized(16.0F, 8.0F).passengerAttachments(3.0F).clientTrackingRange(10).build(key));
		FabricDefaultAttributeRegistry.register(TYPE, EnderDragon.createAttributes());

		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.dimension() == AxolotlDimension.LEVEL && level.getGameTime() % CHECK_INTERVAL == 0) {
				spawnNearPlayers(level);
			}
		});
	}

	static void onKilled(ServerLevel level) {
		lastKilled = level.getGameTime();
	}

	private static void spawnNearPlayers(ServerLevel level) {
		if (level.getGameTime() - lastKilled < RESPAWN_TICKS) {
			return;
		}
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() || !level.getEntitiesOfClass(AxolotlDragon.class, new AABB(player.blockPosition()).inflate(RANGE)).isEmpty()) {
				continue;
			}
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
			int x = (int) (player.getX() + Math.cos(angle) * 60.0);
			int z = (int) (player.getZ() + Math.sin(angle) * 60.0);
			if (!level.hasChunkAt(new BlockPos(x, 0, z))) {
				continue;
			}
			int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			AxolotlDragon dragon = TYPE.create(level, EntitySpawnReason.NATURAL);
			if (dragon != null) {
				Vec3 pos = new Vec3(x + 0.5, Math.max(ground, level.getSeaLevel()) + 35.0, z + 0.5);
				dragon.snapTo(pos.x, pos.y, pos.z, level.getRandom().nextFloat() * 360.0F, 0.0F);
				dragon.setHome(pos);
				level.addFreshEntity(dragon);
			}
			return; // one at a time
		}
	}
}
