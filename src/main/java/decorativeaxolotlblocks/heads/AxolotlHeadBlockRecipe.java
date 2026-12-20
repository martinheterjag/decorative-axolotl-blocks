package decorativeaxolotlblocks.heads;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Eight blocks of wool around a bucket of axolotl make eight axolotl head blocks in the colour of the
 * axolotl in the bucket. An ordinary recipe can't look inside the bucket, so this one does.
 *
 * <p>JSON: {@code {"type": "decorative_axolotl_blocks:axolotl_head_blocks", "wool": "minecraft:white_wool"}}
 */
public class AxolotlHeadBlockRecipe extends CustomRecipe {
	public static final int COUNT = 8;
	public static final MapCodec<AxolotlHeadBlockRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
		i -> i.group(Ingredient.CODEC.fieldOf("wool").forGetter(r -> r.wool)).apply(i, AxolotlHeadBlockRecipe::new)
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, AxolotlHeadBlockRecipe> STREAM_CODEC =
		Ingredient.CONTENTS_STREAM_CODEC.map(AxolotlHeadBlockRecipe::new, r -> r.wool);
	public static final RecipeSerializer<AxolotlHeadBlockRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Ingredient wool;

	public AxolotlHeadBlockRecipe(final Ingredient wool) {
		this.wool = wool;
	}

	@Override
	public boolean matches(final CraftingInput input, final Level level) {
		if (input.width() != 3 || input.height() != 3) {
			return false;
		}
		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = input.getItem(slot);
			boolean ok = slot == 4 ? stack.is(Items.AXOLOTL_BUCKET) : wool.test(stack);
			if (!ok) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack assemble(final CraftingInput input) {
		Axolotl.Variant variant = input.getItem(4).getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
		return new ItemStack(AxolotlHeadBlocks.BLOCKS.get(variant), COUNT);
	}

	@Override
	public CraftingBookCategory category() {
		return CraftingBookCategory.BUILDING;
	}

	@Override
	public RecipeSerializer<AxolotlHeadBlockRecipe> getSerializer() {
		return SERIALIZER;
	}
}
