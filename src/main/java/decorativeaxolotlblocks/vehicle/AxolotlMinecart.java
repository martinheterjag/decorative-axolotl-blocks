package decorativeaxolotlblocks.vehicle;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A rideable minecart that looks like an axolotl. Each axolotl colour has its own entity type.
 *
 * <p>A vanilla minecart looks the same from both ends, so vanilla doesn't track which end is the
 * front: on rails it is drawn along the rail. An axolotl has a head, so this minecart keeps a
 * heading: the direction it last moved in. A new minecart looks at the nearest player, usually
 * the one who placed it. The heading is synced to clients and saved with the minecart.
 */
public class AxolotlMinecart extends Minecart {
	private static final EntityDataAccessor<Float> HEADING = SynchedEntityData.defineId(AxolotlMinecart.class, EntityDataSerializers.FLOAT);
	private static final String HEADING_TAG = "AxolotlHeading";
	/** Squared distance per tick a minecart must move before its heading follows the movement. */
	private static final double MIN_MOVEMENT_SQR = 1.0E-5;

	private final Axolotl.Variant variant;

	public AxolotlMinecart(final EntityType<?> type, final Level level, final Axolotl.Variant variant) {
		super(type, level);
		this.variant = variant;
	}

	public Axolotl.Variant variant() {
		return variant;
	}

	/** Direction the axolotl looks, as {@code atan2(dz, dx)} in radians, or NaN before it is known. */
	public float heading() {
		return this.entityData.get(HEADING);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(HEADING, Float.NaN);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide()) {
			updateHeading();
		}
	}

	private void updateHeading() {
		double dx = this.getX() - this.xo;
		double dz = this.getZ() - this.zo;
		if (dx * dx + dz * dz > MIN_MOVEMENT_SQR) {
			this.entityData.set(HEADING, (float) Mth.atan2(dz, dx));
		} else if (Float.isNaN(heading())) {
			Player player = this.level().getNearestPlayer(this, 8.0);
			float towardsPlayer = player == null ? 0.0F : (float) Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX());
			this.entityData.set(HEADING, towardsPlayer);
		}
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (!Float.isNaN(heading())) {
			output.putFloat(HEADING_TAG, heading());
		}
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(HEADING, input.getFloatOr(HEADING_TAG, Float.NaN));
	}

	@Override
	protected Item getDropItem() {
		return AxolotlVehicles.minecartItem(variant);
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(getDropItem());
	}
}
