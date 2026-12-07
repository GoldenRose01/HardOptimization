package it.hardoptimization.mixin.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(LevelTicks.class)
public abstract class LevelTicksMixin<T> {
	@Shadow
	@Final
	private Long2ObjectMap<LevelChunkTicks<T>> allContainers;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void hardopt$skipEmptyLevelTicks(long gameTime, int maxAllowedTicks, BiConsumer<BlockPos, T> ticker, CallbackInfo ci) {
		if (this.allContainers.isEmpty()) {
			ci.cancel();
		}
	}
}
