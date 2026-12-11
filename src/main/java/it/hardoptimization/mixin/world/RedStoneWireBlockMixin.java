package it.hardoptimization.mixin.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RedstoneWireBlock.class)
public abstract class RedStoneWireBlockMixin {
	@Shadow
	protected abstract int calculateTargetStrength(Level level, BlockPos pos);

	@Inject(method = "updatePowerStrength", at = @At("HEAD"), cancellable = true)
	private void hardopt$skipNoOpPowerUpdate(Level level, BlockPos pos, BlockState state, @Nullable Orientation orientation, boolean updateShape, CallbackInfo ci) {
		if (!level.isClientSide() && !updateShape) {
			int current = state.getValue(RedstoneWireBlock.POWER);
			int target = this.calculateTargetStrength(level, pos);
			if (current == target) {
				ci.cancel();
			}
		}
	}
}
