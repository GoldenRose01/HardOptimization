package it.hardoptimization.memory;

import net.minecraft.core.BlockPos;

import java.util.ArrayDeque;

/**
 * Thread-local pool of {@link BlockPos.MutableBlockPos} to eliminate
 * temporary heap allocations in hot-path physics, fluid, and raycast loops.
 */
public final class PooledMutablePos implements AutoCloseable {
	private static final int MAX_POOL_SIZE = 32;
	private static final ThreadLocal<ArrayDeque<PooledMutablePos>> POOL = ThreadLocal.withInitial(() -> new ArrayDeque<>(MAX_POOL_SIZE));

	private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

	private PooledMutablePos() {
	}

	public static PooledMutablePos acquire() {
		ArrayDeque<PooledMutablePos> deque = POOL.get();
		PooledMutablePos entry = deque.pollFirst();
		return entry != null ? entry : new PooledMutablePos();
	}

	public static PooledMutablePos acquire(int x, int y, int z) {
		PooledMutablePos entry = acquire();
		entry.pos.set(x, y, z);
		return entry;
	}

	public BlockPos.MutableBlockPos pos() {
		return this.pos;
	}

	@Override
	public void close() {
		ArrayDeque<PooledMutablePos> deque = POOL.get();
		if (deque.size() < MAX_POOL_SIZE) {
			deque.offerFirst(this);
		}
	}
}
