package decorativeaxolotlblocks.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import decorativeaxolotlblocks.dimension.AxolotlDragon;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.AABB;

/**
 * Makes room for the Axolotl Dragon in the ender dragon: its own entity type, no hits or wing
 * buffets while it is calm, and no blocks broken as it flies.
 */
@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
	@ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V"), index = 0)
	private static EntityType<?> decorativeAxolotlBlocks$ownType(EntityType<?> type) {
		return AxolotlDragon.typeBeingConstructed(type);
	}

	@Inject(method = "knockBack", at = @At("HEAD"), cancellable = true)
	private void decorativeAxolotlBlocks$calmWings(ServerLevel level, List<Entity> entities, CallbackInfo ci) {
		if ((Object) this instanceof AxolotlDragon dragon && !dragon.isAngry()) {
			ci.cancel();
		}
	}

	@Inject(method = "hurt(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)V", at = @At("HEAD"), cancellable = true)
	private void decorativeAxolotlBlocks$calmHead(ServerLevel level, List<Entity> entities, CallbackInfo ci) {
		if ((Object) this instanceof AxolotlDragon dragon && !dragon.isAngry()) {
			ci.cancel();
		}
	}

	@Inject(method = "checkWalls", at = @At("HEAD"), cancellable = true)
	private void decorativeAxolotlBlocks$breakNothing(ServerLevel level, AABB bb, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof AxolotlDragon) {
			cir.setReturnValue(false);
		}
	}
}
