package decorativeaxolotlblocks.clothing;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Shapeless: a leather armour piece and a bucket of axolotl make that piece of axolotl clothing,
 * in the colour of the axolotl in the bucket. An ordinary recipe can't look inside the bucket, so
 * this one does. The armour's enchantments, wear and name carry over; the bucket is used up.
 *
 * <p>JSON: {@code {"type": "decorative_axolotl_blocks:axolotl_clothing", "base": "minecraft:leather_helmet", "piece": "hood"}}
 */
public class AxolotlClothingRecipe extends CustomRecipe {
	public static final MapCodec<AxolotlClothingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
		i -> i.group(
				Ingredient.CODEC.fieldOf("base").forGetter(r -> r.base),
				ClothingPiece.CODEC.fieldOf("piece").forGetter(r -> r.piece)
			)
			.apply(i, AxolotlClothingRecipe::new)
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, AxolotlClothingRecipe> STREAM_CODEC = StreamCodec.composite(
		Ingredient.CONTENTS_STREAM_CODEC,
		r -> r.base,
		ByteBufCodecs.STRING_UTF8.map(ClothingPiece::valueOf, ClothingPiece::name),
		r -> r.piece,
		AxolotlClothingRecipe::new
	);
	public static final RecipeSerializer<AxolotlClothingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Ingredient base;
	private final ClothingPiece piece;

	public AxolotlClothingRecipe(final Ingredient base, final ClothingPiece piece) {
		this.base = base;
		this.piece = piece;
	}

	@Override
	public boolean matches(final CraftingInput input, final Level level) {
		return find(input) != null;
	}

	@Override
	public ItemStack assemble(final CraftingInput input) {
		ItemStack[] found = find(input);
		if (found == null) {
			return ItemStack.EMPTY;
		}
		Axolotl.Variant variant = found[1].getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
		ItemStack result = TransmuteRecipe.createWithOriginalComponents(new ItemStackTemplate(AxolotlClothing.item(piece, variant)), found[0]);
		// Axolotl clothing has its own colours, so leather dye doesn't apply.
		result.remove(DataComponents.DYED_COLOR);
		return result;
	}

	/** The armour piece and the bucket, if the grid holds exactly those two. */
	private ItemStack @Nullable [] find(final CraftingInput input) {
		if (input.ingredientCount() != 2) {
			return null;
		}
		ItemStack armour = null;
		ItemStack bucket = null;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.is(Items.AXOLOTL_BUCKET)) {
				bucket = stack;
			} else if (base.test(stack)) {
				armour = stack;
			}
		}
		return armour != null && bucket != null ? new ItemStack[] {armour, bucket} : null;
	}

	@Override
	public RecipeSerializer<AxolotlClothingRecipe> getSerializer() {
		return SERIALIZER;
	}
}
