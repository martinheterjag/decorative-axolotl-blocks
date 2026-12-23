package decorativeaxolotlblocks.mobs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.level.Level;

/** A brown turtle with a brown axolotl's head, living on the tropical islands of the Axolotl Ocean. */
public class AxolotlTurtle extends Turtle {
	public AxolotlTurtle(final EntityType<? extends Turtle> type, final Level level) {
		super(type, level);
	}

	@Override
	public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
		return AxolotlMobs.walkTargetValue(level, pos, super.getWalkTargetValue(pos, level));
	}
}
