package decorativeaxolotlblocks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import decorativeaxolotlblocks.block.AxolotlGlassBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Vanilla glass hides its face towards an axolotl glass block of the same colour, as it does towards itself. */
@Mixin(HalfTransparentBlock.class)
public abstract class HalfTransparentBlockMixin {
	@Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
	private void decorativeAxolotlBlocks$joinAxolotlGlass(BlockState state, BlockState neighborState, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		if (neighborState.getBlock() instanceof AxolotlGlassBlock axolotlGlass && axolotlGlass.isSameGlass(state)) {
			cir.setReturnValue(true);
		}
	}
}
