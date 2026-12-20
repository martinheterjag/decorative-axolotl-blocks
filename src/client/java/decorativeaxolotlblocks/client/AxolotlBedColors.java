package decorativeaxolotlblocks.client;

import java.util.List;

import decorativeaxolotlblocks.beds.AxolotlBeds;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

/**
 * Blanket colours of the axolotl beds: each axolotl's complementary colour (the opposite hue on the
 * colour wheel), softened to a pastel so the axolotl stands out without clashing. The bed models
 * mark the blanket with tint index 0. Keep in step with BLANKET_COLOURS in tools/generate_resources.py.
 */
public final class AxolotlBedColors {
	private AxolotlBedColors() {
	}

	public static int blanket(Axolotl.Variant variant) {
		return switch (variant) {
			case LUCY -> 0xFF9FD8B8; // pink axolotl, mint green blanket
			case WILD -> 0xFF7FA7C9; // brown axolotl, steel blue blanket
			case GOLD -> 0xFFA49AD8; // yellow axolotl, lavender blanket
			case CYAN -> 0xFFF0A58F; // pale blue axolotl, coral blanket
			case BLUE -> 0xFFE8C866; // blue axolotl, butter yellow blanket
		};
	}

	public static void register() {
		for (Axolotl.Variant variant : Axolotl.Variant.values()) {
			BlockColorRegistry.register(List.of(BlockTintSources.constant(blanket(variant))), AxolotlBeds.ADULT.get(variant), AxolotlBeds.BABY.get(variant));
		}
	}
}
