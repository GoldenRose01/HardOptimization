package it.hardoptimization.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin extends Entity {
	@Unique
	private int hardopt$xpMergeCooldown = 0;

	protected ExperienceOrbMixin(EntityType<?> type, Level level) {
		super(type, level);
	}

	@Inject(method = "scanForMerges", at = @At("HEAD"), cancellable = true)
	private void hardopt$throttleScanForMerges(CallbackInfo ci) {
		if (this.isRemoved()) {
			ci.cancel();
			return;
		}
		if (this.hardopt$xpMergeCooldown > 0) {
			this.hardopt$xpMergeCooldown--;
			ci.cancel();
			return;
		}
		boolean stationary = this.getDeltaMovement().lengthSqr() < 1.0E-5;
		this.hardopt$xpMergeCooldown = stationary ? 10 : 4;
	}
}
