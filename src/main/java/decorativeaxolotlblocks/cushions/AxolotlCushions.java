package decorativeaxolotlblocks.cushions;

import java.util.EnumMap;
import java.util.Map;

import decorativeaxolotlblocks.DecorativeAxolotlBlocks;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Axolotl cushions, one entity type and item per axolotl colour. Emptying a bucket of axolotl on any
 * cushion turns it into the axolotl cushion of that colour. The bucket is left empty.
 */
public final class AxolotlCushions {
	public static final Map<Axolotl.Variant, EntityType<AxolotlCushion>> TYPES = new EnumMap<>(Axolotl.Variant.class);
	public static final Map<Axolotl.Variant, Item> ITEMS = new EnumMap<>(Axolotl.Variant.class);

	private AxolotlCushions() {
	}

	public static String name(Axolotl.Variant variant) {
		return variant.getSerializedName() + "_axolotl_cushion";
	}

	/** Wool of about the axolotl's colour, for the particles when a cushion breaks. */
	public static DyeColor woolColour(Axolotl.Variant variant) {
		return switch (variant) {
			case LUCY -> DyeColor.PINK;
			case WILD -> DyeColor.BROWN;
			case GOLD -> DyeColor.YELLOW;
			case CYAN -> DyeColor.LIGHT_BLUE;
			case BLUE -> DyeColor.BLUE;
		};
	}

	public static void register() {
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DecorativeAxolotlBlocks.id(name(variant)));
			// Sized and tracked like the vanilla cushion.
			EntityType<AxolotlCushion> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
				EntityType.Builder.<AxolotlCushion>of((t, level) -> new AxolotlCushion(t, level, variant), MobCategory.MISC)
					.noLootTable()
					.sized(1.0F, 0.25F)
					.clientTrackingRange(10)
					.updateInterval(Integer.MAX_VALUE)
					.dontTrackDeltas()
					.build(key));
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
			Item item = Registry.register(BuiltInRegistries.ITEM, itemKey, new AxolotlCushionItem(type, new Item.Properties().setId(itemKey).stacksTo(16)));
			TYPES.put(variant, type);
			ITEMS.put(variant, item);
		}

		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET) || !(entity instanceof Cushion old) || !old.isAlive() || old.isVehicle()) {
				return InteractionResult.PASS;
			}
			Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
			EntityType<AxolotlCushion> type = TYPES.get(variant);
			if (old.getType() == type) {
				return InteractionResult.PASS;
			}
			if (level instanceof ServerLevel serverLevel) {
				AxolotlCushion cushion = type.create(serverLevel, EntitySpawnReason.CONVERSION);
				if (cushion == null) {
					return InteractionResult.FAIL;
				}
				cushion.snapTo(old.getX(), old.getY(), old.getZ(), old.getYRot(), 0.0F);
				cushion.setCustomName(old.getCustomName());
				old.discard();
				serverLevel.addFreshEntity(cushion);
				level.playSound(null, cushion.getX(), cushion.getY(), cushion.getZ(), SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.NEUTRAL, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.ENTITY_INTERACT, cushion.position());
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}

}
