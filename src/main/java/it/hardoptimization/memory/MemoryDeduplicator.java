package it.hardoptimization.memory;

import net.minecraft.world.phys.shapes.VoxelShape;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lightweight bounded interning/deduplication for repetitive {@link VoxelShape}
 * instances and string keys to reduce JVM heap pressure.
 */
public final class MemoryDeduplicator {
	private static final int MAX_SHAPE_CACHE = 4096;
	private static final Map<VoxelShape, WeakReference<VoxelShape>> SHAPE_INTERN = new WeakHashMap<>(512);

	private MemoryDeduplicator() {
	}

	public static synchronized VoxelShape internShape(VoxelShape shape) {
		if (shape == null || shape.isEmpty()) {
			return shape;
		}
		WeakReference<VoxelShape> ref = SHAPE_INTERN.get(shape);
		if (ref != null) {
			VoxelShape existing = ref.get();
			if (existing != null) {
				return existing;
			}
		}
		if (SHAPE_INTERN.size() >= MAX_SHAPE_CACHE) {
			SHAPE_INTERN.clear();
		}
		SHAPE_INTERN.put(shape, new WeakReference<>(shape));
		return shape;
	}
}
