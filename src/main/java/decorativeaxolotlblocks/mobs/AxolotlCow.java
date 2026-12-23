package decorativeaxolotlblocks.mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A yellow cow with a golden axolotl's head. Milked and bred like a cow; its calves are axolotl cows too. */
public class AxolotlCow extends Cow {
	public AxolotlCow(final EntityType<? extends Cow> type, final Level level) {
		super(type, level);
	}

	@Override
	public @Nullable Cow getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		return AxolotlMobs.COW.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
		return AxolotlMobs.walkTargetValue(level, pos, super.getWalkTargetValue(pos, level));
	}
}
