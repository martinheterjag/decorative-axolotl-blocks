package decorativeaxolotlblocks.dimension;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import decorativeaxolotlblocks.ModBlocks;
import decorativeaxolotlblocks.StatueMaterial;

/**
 * The Axolotl Dragon: the ender dragon's body in axolotl pink, glittering in the colours of the
 * rainbow as it flies. It circles its home in peace and breaks no blocks, until a player hurts it;
 * then it charges that player and spits fireballs until it has not been hit for half a minute, or
 * the player is gone. Its own flight replaces the ender dragon's, which is made for the End.
 */
public class AxolotlDragon extends EnderDragon {
	private static final ThreadLocal<EntityType<?>> CONSTRUCTING = new ThreadLocal<>();
	private static final EntityDataAccessor<Boolean> DATA_ANGRY = SynchedEntityData.defineId(AxolotlDragon.class, EntityDataSerializers.BOOLEAN);
	/** How long it stays angry without being hit, in ticks. */
	private static final int CALM_DOWN_TICKS = 600;
	private static final double ARRIVED = 14.0 * 14.0;

	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS);
	private @Nullable Vec3 home;
	private @Nullable Vec3 target;
	private @Nullable UUID angryAt;
	private int ticksSinceHit;
	private int charges;
	/** The direction of the current swoop at the player. */
	private @Nullable Vec3 swoop;

	/** The ender dragon's constructor names its own type; {@code EnderDragonMixin} hands it ours instead. */
	public static AxolotlDragon create(EntityType<AxolotlDragon> type, Level level) {
		CONSTRUCTING.set(type);
		try {
			return new AxolotlDragon(type, level);
		} finally {
			CONSTRUCTING.remove();
		}
	}

	public static EntityType<?> typeBeingConstructed(EntityType<?> fallback) {
		EntityType<?> type = CONSTRUCTING.get();
		return type != null ? type : fallback;
	}

	private AxolotlDragon(EntityType<AxolotlDragon> type, Level level) {
		super(type, level);
		this.bossEvent.setVisible(false);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_ANGRY, false);
	}

	public boolean isAngry() {
		return this.entityData.get(DATA_ANGRY);
	}

	private void setAngry(@Nullable UUID player) {
		this.angryAt = player;
		this.entityData.set(DATA_ANGRY, player != null);
		this.bossEvent.setVisible(player != null);
		this.ticksSinceHit = 0;
		this.target = null;
	}

	public void setHome(Vec3 home) {
		this.home = home;
	}

	@Override
	public void aiStep() {
		if (this.level() instanceof ServerLevel level && !this.isNoAi() && !this.isDeadOrDying()
			&& this.getPhaseManager().getCurrentPhase().getPhase() != EnderDragonPhase.DYING) {
			this.steer(level);
			this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		}
		super.aiStep();
		if (this.level().isClientSide() && !this.isDeadOrDying()) {
			this.sparkle();
		}
	}

	private void steer(ServerLevel level) {
		if (this.home == null) {
			this.home = this.position();
		}
		ServerPlayer enemy = this.angryAt == null ? null : level.getServer().getPlayerList().getPlayer(this.angryAt);
		if (this.angryAt != null && (enemy == null || enemy.level() != level || !enemy.isAlive() || enemy.isSpectator() || enemy.isCreative()
			|| enemy.distanceToSqr(this) > 160.0 * 160.0 || ++this.ticksSinceHit > CALM_DOWN_TICKS)) {
			this.setAngry(null);
			enemy = null;
		}
		boolean charging = this.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.CHARGING_PLAYER;
		if (!charging || this.target == null || this.arrived(this.target)) {
			this.target = enemy != null ? this.attackTarget(level, enemy) : this.wanderTarget(level);
			// Back through hovering, so the charge starts afresh.
			this.getPhaseManager().setPhase(EnderDragonPhase.HOVERING);
			this.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
			this.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(this.target);
		} else if (enemy != null && this.charges % 2 == 0 && this.swoop != null) {
			// Swooping: keep aiming through where the player is now, and out the other side.
			this.target = this.swoopThrough(enemy);
			this.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(this.target);
		}
		if (enemy != null && this.charges % 2 == 1 && this.tickCount % 50 == 0 && enemy.distanceToSqr(this) < 64.0 * 64.0) {
			this.spitFire(level, enemy);
		}
	}

	/** Close enough, sideways and in height: the dragon turns slowly, and would circle a point it misses. */
	private boolean arrived(Vec3 point) {
		double dx = point.x - this.getX();
		double dz = point.z - this.getZ();
		return dx * dx + dz * dz < ARRIVED && Math.abs(point.y - this.getY()) < 12.0;
	}

	private void spitFire(ServerLevel level, ServerPlayer enemy) {
		Vec3 from = this.head.position();
		Vec3 direction = enemy.getEyePosition().subtract(from).normalize();
		DragonFireball fireball = new DragonFireball(level, this, direction);
		fireball.snapTo(from.x, from.y, from.z, 0.0F, 0.0F);
		level.addFreshEntity(fireball);
	}

	/** Every other target is a swoop through the player; between swoops it pulls away, spitting fire. */
	private Vec3 attackTarget(ServerLevel level, ServerPlayer enemy) {
		this.charges++;
		if (this.charges % 2 == 0) {
			this.swoop = enemy.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
			return this.swoopThrough(enemy);
		}
		this.spitFire(level, enemy);
		double angle = this.random.nextDouble() * Math.PI * 2.0;
		return enemy.position().add(Math.cos(angle) * 32.0, 10.0 + this.random.nextInt(8), Math.sin(angle) * 32.0);
	}

	private Vec3 swoopThrough(ServerPlayer enemy) {
		return enemy.position().add(this.swoop.x * 16.0, 0.5, this.swoop.z * 16.0);
	}

	/** A point around home, high over the ground there. */
	private Vec3 wanderTarget(ServerLevel level) {
		double angle = this.random.nextDouble() * Math.PI * 2.0;
		double distance = 30.0 + this.random.nextDouble() * 40.0;
		int x = Mth.floor(this.home.x + Math.cos(angle) * distance);
		int z = Mth.floor(this.home.z + Math.sin(angle) * distance);
		double ground = level.hasChunkAt(new BlockPos(x, 0, z))
			? level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) : this.home.y - 30.0;
		return new Vec3(x + 0.5, Math.max(ground, level.getSeaLevel()) + 25.0 + this.random.nextInt(15), z + 0.5);
	}

	/** Rainbow glitter from the body, wings and tail. */
	private void sparkle() {
		for (EnderDragonPart part : this.getSubEntities()) {
			AABB box = part.getBoundingBox().inflate(0.5);
			int colour = Mth.hsvToRgb(this.random.nextFloat(), 0.85F, 1.0F);
			this.level().addParticle(new DustParticleOptions(colour, 2.0F + this.random.nextFloat() * 2.0F),
				Mth.lerp(this.random.nextDouble(), box.minX, box.maxX),
				Mth.lerp(this.random.nextDouble(), box.minY, box.maxY),
				Mth.lerp(this.random.nextDouble(), box.minZ, box.maxZ), 0.0, 0.0, 0.0);
		}
	}

	@Override
	public boolean hurt(ServerLevel level, EnderDragonPart part, DamageSource source, float damage) {
		if (source.getEntity() instanceof Player player && !player.isCreative() && !player.isSpectator()) {
			if (!player.getUUID().equals(this.angryAt)) {
				this.setAngry(player.getUUID());
			}
			this.ticksSinceHit = 0;
		}
		return super.hurt(level, part, source, damage);
	}

	@Override
	protected void handleKillingBlow() {
		// The ender dragon flies off to the End's podium to die; ours comes down where it is.
		this.setFightOrigin(this.blockPosition().subtract(net.minecraft.world.level.dimension.end.EnderDragonFight.getPodiumLocation(BlockPos.ZERO)));
		this.bossEvent.setProgress(0.0F);
		super.handleKillingBlow();
	}

	@Override
	protected void tickDeath() {
		super.tickDeath();
		if (this.isRemoved() && this.level() instanceof ServerLevel level) {
			// A trophy: a golden axolotl statue.
			this.spawnAtLocation(level, new ItemStack(ModBlocks.AXOLOTL_STATUES.get(StatueMaterial.GOLD)));
			AxolotlDragons.onKilled(level);
		}
	}

	/** Leaves when nobody is near, unless it is fighting; another comes when players are around. */
	@Override
	public void checkDespawn() {
		// Spectators count too: the dragon stays to be watched.
		if (!this.isAngry() && !this.isDeadOrDying() && this.level().players().stream().noneMatch(p -> p.distanceToSqr(this) < 256.0 * 256.0)) {
			this.discard();
		}
	}

	@Override
	public boolean removeWhenFarAway(double distanceSqr) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	protected float getSoundVolume() {
		return this.isAngry() ? 5.0F : 2.0F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (this.home != null) {
			output.store("home", Vec3.CODEC, this.home);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.home = input.read("home", Vec3.CODEC).orElse(null);
	}
}
