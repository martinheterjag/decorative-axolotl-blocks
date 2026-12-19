package decorativeaxolotlblocks.vehicle;

import java.util.List;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.Raft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/**
 * Using a bucket of axolotl on a plain minecart or a boat (any wood, or a bamboo raft) turns it into
 * an axolotl minecart or axolotl boat of that axolotl's colour. Chest boats and the other minecarts
 * are left alone, so nothing inside them is lost.
 */
public final class VehicleConversion {
	private VehicleConversion() {
	}

	public static void register() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET) || !entity.isAlive()) {
				return InteractionResult.PASS;
			}
			Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
			EntityType<?> newType = convertedType(entity, variant);
			if (newType == null) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel) {
				Entity converted = newType.create(serverLevel, EntitySpawnReason.CONVERSION);
				if (converted == null) {
					return InteractionResult.FAIL;
				}
				converted.snapTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
				converted.setDeltaMovement(entity.getDeltaMovement());
				converted.setCustomName(entity.getCustomName());
				List<Entity> passengers = List.copyOf(entity.getPassengers());
				entity.ejectPassengers();
				entity.discard();
				serverLevel.addFreshEntity(converted);
				for (Entity passenger : passengers) {
					passenger.startRiding(converted, true, true);
				}
				level.playSound(null, converted.blockPosition(), SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.NEUTRAL, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.ENTITY_INTERACT, converted.position());
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

	private static @Nullable EntityType<?> convertedType(Entity entity, Axolotl.Variant variant) {
		EntityType<?> type = entity.getType();
		boolean minecart = type == EntityTypes.MINECART || AxolotlVehicles.MINECARTS.containsValue(type);
		if (minecart) {
			return type == AxolotlVehicles.MINECARTS.get(variant) ? null : AxolotlVehicles.MINECARTS.get(variant);
		}
		if (entity instanceof Boat || entity instanceof Raft) {
			return type == AxolotlVehicles.BOATS.get(variant) ? null : AxolotlVehicles.BOATS.get(variant);
		}
		return null;
	}
}
