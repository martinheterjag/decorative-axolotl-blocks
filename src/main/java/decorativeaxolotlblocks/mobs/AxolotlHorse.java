package decorativeaxolotlblocks.mobs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * A cyan horse with a cyan axolotl's head. Tamed, saddled, armoured and ridden like a horse; its foals
 * (with another axolotl horse or a horse) are axolotl horses too, with speed, jump and health mixed
 * from both parents.
 */
public class AxolotlHorse extends Horse {
	public AxolotlHorse(final EntityType<? extends Horse> type, final Level level) {
		super(type, level);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		if (!(partner instanceof Horse)) {
			return super.getBreedOffspring(level, partner);
		}
		AxolotlHorse foal = AxolotlMobs.HORSE.create(level, EntitySpawnReason.BREEDING);
		if (foal != null) {
			this.setOffspringAttributes(partner, foal);
		}
		return foal;
	}

	@Override
	public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
		return AxolotlMobs.walkTargetValue(level, pos, super.getWalkTargetValue(pos, level));
	}
}
