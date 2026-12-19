package decorativeaxolotlblocks.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A rideable minecart that looks like an axolotl. Each axolotl colour has its own entity type. */
public class AxolotlMinecart extends Minecart {
	private final Axolotl.Variant variant;

	public AxolotlMinecart(final EntityType<?> type, final Level level, final Axolotl.Variant variant) {
		super(type, level);
		this.variant = variant;
	}

	public Axolotl.Variant variant() {
		return variant;
	}

	@Override
	protected Item getDropItem() {
		return AxolotlVehicles.minecartItem(variant);
	}

	@Override
	public ItemStack getPickResult() {
		return new ItemStack(getDropItem());
	}
}
