package it.hardoptimization.mixin.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {
	protected MobMixin(EntityType<? extends LivingEntity> type, Level level) {
		super(type, level);
	}

	@Shadow
	public abstract LivingEntity getTarget();

	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void hardopt$throttleFreeFallAi(CallbackInfo ci) {
		if (this.getTarget() == null && !this.onGround() && !this.isInWater()
			&& this.getDeltaMovement().y < -0.5 && (this.tickCount & 1) != 0) {
			ci.cancel();
		}
	}
}
