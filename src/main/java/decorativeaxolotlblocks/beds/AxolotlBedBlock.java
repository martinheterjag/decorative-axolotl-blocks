package decorativeaxolotlblocks.beds;

import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;

/** A bed with an axolotl blanket: one big axolotl, or a pattern of baby axolotls. It works like any bed. */
public class AxolotlBedBlock extends BedBlock {
	private final Axolotl.Variant variant;
	private final boolean baby;

	public AxolotlBedBlock(final Axolotl.Variant variant, final boolean baby, final Properties properties) {
		// The frame and sheet are white; the colour comes from the axolotls on the blanket.
		super(DyeColor.WHITE, properties);
		this.variant = variant;
		this.baby = baby;
	}

	public Axolotl.Variant variant() {
		return variant;
	}

	public boolean baby() {
		return baby;
	}
}
