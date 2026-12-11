package it.hardoptimization.mixin.world;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Level.class)
public abstract class LevelBlockEntityMixin {
	@Shadow
	@Final
	private boolean isClientSide;

	@Shadow
	@Final
	protected List<TickingBlockEntity> blockEntityTickers;

	@Inject(method = "tickBlockEntities", at = @At("HEAD"))
	private void hardopt$compactRemovedBlockEntityTickers(CallbackInfo ci) {
		if (this.isClientSide) {
			return;
		}
		List<TickingBlockEntity> tickers = this.blockEntityTickers;
		int size = tickers.size();
		if (size == 0) {
			return;
		}
		int write = 0;
		for (int read = 0; read < size; read++) {
			TickingBlockEntity ticker = tickers.get(read);
			if (!ticker.isRemoved()) {
				if (write != read) {
					tickers.set(write, ticker);
				}
				write++;
			}
		}
		if (write < size) {
			tickers.subList(write, size).clear();
		}
	}
}
