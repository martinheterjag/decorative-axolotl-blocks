package decorativeaxolotlblocks.cushions;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * A cushion shaped like an axolotl. Apart from its looks and the item it drops, it is a vanilla
 * cushion: you sit on it by using it, and it stays on the block it was placed on.
 */
public class AxolotlCushion extends Cushion {
	private final Axolotl.Variant variant;

	@SuppressWarnings("unchecked")
	public AxolotlCushion(final EntityType<AxolotlCushion> type, final Level level, final Axolotl.Variant variant) {
		// Cushion only takes its own entity type; ours is one too, just with a different factory.
		super((EntityType<Cushion>) (EntityType<?>) type, level);
		this.variant = variant;
	}

	public Axolotl.Variant variant() {
		return variant;
	}

	@Override
	public void dropItem(final ServerLevel level, final @Nullable Entity causedBy) {
		this.playSound(SoundEvents.CUSHION_BREAK, 1.0F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WOOL.pick(AxolotlCushions.woolColour(variant)).defaultBlockState()),
			this.getX(), this.getY(2.0 / 3.0), this.getZ(), 10, this.getBbWidth() / 4.0F, this.getBbHeight() / 4.0F, this.getBbWidth() / 4.0F, 0.05);
		if (level.getGameRules().get(GameRules.ENTITY_DROPS) && !(causedBy instanceof Player player && player.hasInfiniteMaterials())) {
			ItemEntity item = this.spawnAtLocation(level, this.getPickResult());
			if (item != null && causedBy instanceof LightningBolt) {
				item.setInvulnerableTime(20);
			}
		}
	}

	@Override
	public ItemStack getPickResult() {
		ItemStack stack = new ItemStack(AxolotlCushions.ITEMS.get(variant));
		stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
		return stack;
	}
}
