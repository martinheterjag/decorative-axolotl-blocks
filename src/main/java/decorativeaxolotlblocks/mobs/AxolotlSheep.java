package decorativeaxolotlblocks.mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;

/**
 * A sheep with a blue axolotl's head. Its wool is any of the sixteen colours, each as likely; it is
 * sheared, dyed and bred like a sheep, and its lambs are axolotl sheep too.
 */
public class AxolotlSheep extends Sheep {
	public AxolotlSheep(final EntityType<? extends Sheep> type, final Level level) {
		super(type, level);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason,
			final @Nullable SpawnGroupData groupData) {
		SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnReason, groupData);
		DyeColor[] colours = DyeColor.values();
		this.setColor(colours[this.random.nextInt(colours.length)]);
		return data;
	}

	@Override
	public @Nullable Sheep getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		AxolotlSheep lamb = AxolotlMobs.SHEEP.create(level, EntitySpawnReason.BREEDING);
		if (lamb != null && partner instanceof Sheep other) {
			lamb.setColor(this.random.nextBoolean() ? this.getColor() : other.getColor());
		}
		return lamb;
	}

	@Override
	public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
		return AxolotlMobs.walkTargetValue(level, pos, super.getWalkTargetValue(pos, level));
	}
}
