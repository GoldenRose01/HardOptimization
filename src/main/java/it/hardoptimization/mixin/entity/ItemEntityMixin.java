package it.hardoptimization.mixin.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity {
	@Unique
	private int hardopt$mergeCooldown = 0;

	protected ItemEntityMixin(EntityType<?> type, Level level) {
		super(type, level);
	}

	@Inject(method = "mergeWithNeighbours", at = @At("HEAD"), cancellable = true)
	private void hardopt$adaptiveMergeCooldown(CallbackInfo ci) {
		if (this.hardopt$mergeCooldown > 0) {
			this.hardopt$mergeCooldown--;
			ci.cancel();
			return;
		}
		boolean stationary = this.getDeltaMovement().lengthSqr() < 1.0E-5;
		this.hardopt$mergeCooldown = stationary ? 6 : 2;
	}
}
