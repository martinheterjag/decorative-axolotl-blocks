package decorativeaxolotlblocks;

import decorativeaxolotlblocks.block.AxolotlGlassBlock;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Using a bucket of axolotl on a vanilla glass or stained glass block puts the axolotl inside it. */
public final class GlassFilling {
	private GlassFilling() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(Items.AXOLOTL_BUCKET)) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hit.getBlockPos();
			CaseGlass glass = CaseGlass.of(level.getBlockState(pos).getBlock());
			if (glass == null || !player.mayUseItemAt(pos, hit.getDirection(), stack)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				Axolotl.Variant variant = stack.getOrDefault(DataComponents.AXOLOTL_VARIANT, Axolotl.Variant.DEFAULT);
				boolean baby = stack.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag().getIntOr("Age", 0) < 0;
				Direction facing = player.getDirection().getOpposite();
				BlockState filled = ModBlocks.get(glass, variant, baby).defaultBlockState().setValue(AxolotlGlassBlock.FACING, facing);
				level.setBlockAndUpdate(pos, filled);
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_AXOLOTL, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
			}
			return InteractionResult.SUCCESS;
		});
	}
}
