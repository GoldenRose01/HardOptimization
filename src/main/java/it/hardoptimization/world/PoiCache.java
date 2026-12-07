package it.hardoptimization.world;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bounded TTL cache for repeated POI/structure lookups to avoid MSPT spikes.
 */
public final class PoiCache {
	private static final int MAX_ENTRIES = 2048;
	private static final long TTL_MS = 5000L;

	private record Entry(BlockPos pos, long expiresAt) {
	}

	private static final Map<Long, Entry> CACHE = new ConcurrentHashMap<>(256);

	private PoiCache() {
	}

	public static Optional<BlockPos> get(long key) {
		Entry entry = CACHE.get(key);
		if (entry == null) {
			return Optional.empty();
		}
		if (System.currentTimeMillis() > entry.expiresAt()) {
			CACHE.remove(key);
			return Optional.empty();
		}
		return Optional.ofNullable(entry.pos());
	}

	public static void put(long key, BlockPos pos) {
		if (CACHE.size() >= MAX_ENTRIES) {
			CACHE.clear();
		}
		CACHE.put(key, new Entry(pos, System.currentTimeMillis() + TTL_MS));
	}
}
