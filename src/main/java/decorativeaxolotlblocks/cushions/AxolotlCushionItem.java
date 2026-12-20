package decorativeaxolotlblocks.cushions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Places an axolotl cushion on top of a block, the same way the vanilla cushion item does. */
public class AxolotlCushionItem extends Item {
	private final EntityType<AxolotlCushion> type;

	public AxolotlCushionItem(final EntityType<AxolotlCushion> type, final Properties properties) {
		super(properties);
		this.type = type;
	}

	@Override
	public InteractionResult useOn(final UseOnContext original) {
		UseOnContext context = onCollisionShape(original);
		Level level = context.getLevel();
		if (context.getClickedFace() != Direction.UP) {
			return InteractionResult.FAIL;
		}
		BlockPlaceContext placeContext = new BlockPlaceContext(context);
		BlockPos pos = placeContext.getClickedPos();
		Vec3 at = Vec3.atCenterOfWithY(pos, context.getClickLocation().y);
		AABB box = type.getSpawnAABB(at);
		if (!Cushion.canBePlacedAt(level, box)) {
			return InteractionResult.FAIL;
		}
		ItemStack stack = original.getItemInHand();
		if (level instanceof ServerLevel serverLevel) {
			if (!serverLevel.getEntitiesOfClass(Cushion.class, box).isEmpty()) {
				return InteractionResult.FAIL;
			}
			AxolotlCushion cushion = type.create(serverLevel, EntityType.createDefaultStackConfig(serverLevel, stack, original.getPlayer()), pos,
				EntitySpawnReason.SPAWN_ITEM_USE, true, true);
			if (cushion == null) {
				return InteractionResult.FAIL;
			}
			cushion.snapTo(at, Direction.fromYRot(placeContext.getRotation()).toYRot(), 0.0F);
			serverLevel.addFreshEntity(cushion);
			cushion.destroyIfInFire(serverLevel);
			level.playSound(null, cushion.getX(), cushion.getY(), cushion.getZ(), SoundEvents.CUSHION_PLACE, SoundSource.BLOCKS, 0.75F, 0.8F);
			cushion.gameEvent(GameEvent.ENTITY_PLACE, original.getPlayer());
			stack.consume(1, placeContext.getPlayer());
		}
		return InteractionResult.SUCCESS;
	}

	/** On blocks like slabs or stairs, cushions sit on the collision shape (as in vanilla). */
	private static UseOnContext onCollisionShape(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return context;
		}
		BlockPos pos = context.getClickedPos();
		BlockState state = context.getLevel().getBlockState(pos);
		if (!state.is(BlockTags.CUSHION_USES_COLLISION_SHAPE)) {
			return context;
		}
		Vec3 from = player.getEyePosition();
		Vec3 to = context.getClickLocation().add(context.getClickLocation().subtract(from).normalize().scale(0.001));
		BlockHitResult hit = state.getCollisionShape(context.getLevel(), pos).clip(from, to, pos);
		return hit == null ? context : new UseOnContext(player, context.getHand(), hit);
	}
}
