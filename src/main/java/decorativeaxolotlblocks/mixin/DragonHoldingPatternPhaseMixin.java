package decorativeaxolotlblocks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import decorativeaxolotlblocks.dimension.AxolotlDragon;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;

/**
 * The holding pattern flies between points around the End's centre, at 0, 0. The Axolotl Dragon
 * steers itself, so for it the phase does nothing until it is replaced on the next tick.
 */
@Mixin(DragonHoldingPatternPhase.class)
public abstract class DragonHoldingPatternPhaseMixin extends AbstractDragonPhaseInstance {
	private DragonHoldingPatternPhaseMixin(EnderDragon dragon) {
		super(dragon);
	}

	@Inject(method = "doServerTick", at = @At("HEAD"), cancellable = true)
	private void decorativeAxolotlBlocks$steerSelf(ServerLevel level, CallbackInfo ci) {
		if (this.dragon instanceof AxolotlDragon) {
			ci.cancel();
		}
	}
}
