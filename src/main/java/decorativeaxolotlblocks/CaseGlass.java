package decorativeaxolotlblocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/** A vanilla glass block an axolotl can be put in: clear glass or one of the 16 stained glass colours. */
public record CaseGlass(@Nullable DyeColor color) {
	public static final CaseGlass CLEAR = new CaseGlass(null);
	/** Clear first, then the stained colours in vanilla order. */
	public static final List<CaseGlass> ALL;

	static {
		List<CaseGlass> all = new ArrayList<>();
		all.add(CLEAR);
		for (DyeColor color : DyeColor.values()) {
			all.add(new CaseGlass(color));
		}
		ALL = Collections.unmodifiableList(all);
	}

	/** The vanilla glass block, e.g. {@code minecraft:glass} or {@code minecraft:red_stained_glass}. */
	public Block glassBlock() {
		return color == null ? Blocks.GLASS : Blocks.STAINED_GLASS.pick(color);
	}

	/** Id path of the vanilla glass block, e.g. {@code glass} or {@code red_stained_glass}. */
	public String glassName() {
		return color == null ? "glass" : color.getSerializedName() + "_stained_glass";
	}

	/** The glass type for a vanilla glass block, or {@code null} if the block is not clear or stained glass. */
	public static @Nullable CaseGlass of(Block block) {
		for (CaseGlass glass : ALL) {
			if (glass.glassBlock() == block) {
				return glass;
			}
		}
		return null;
	}
}
