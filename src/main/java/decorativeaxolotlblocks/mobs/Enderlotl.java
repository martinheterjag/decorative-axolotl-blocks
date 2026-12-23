package decorativeaxolotlblocks.mobs;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.Level;

/**
 * A pink enderman with a pink axolotl's head, found only in the Axolotl Dimension. It behaves like an
 * enderman (angry when looked at, teleports, carries blocks) but drops axolotl pearls.
 */
public class Enderlotl extends Enderman {
	public Enderlotl(final EntityType<? extends Enderman> type, final Level level) {
		super(type, level);
	}
}
