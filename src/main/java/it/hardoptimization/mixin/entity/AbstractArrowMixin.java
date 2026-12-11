package it.hardoptimization.mixin.entity;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
	@Shadow
	protected abstract boolean isInGround();

	@Inject(method = "findHitEntity", at = @At("HEAD"), cancellable = true)
	private void hardopt$skipFindHitEntityWhenInGround(Vec3 start, Vec3 end, CallbackInfoReturnable<EntityHitResult> cir) {
		if (this.isInGround()) {
			cir.setReturnValue(null);
		}
	}
}
