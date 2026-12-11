package it.hardoptimization.mixin;

import it.hardoptimization.compat.ModCompat;
import it.hardoptimization.config.HardOptimizationConfig;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class HardOptimizationMixinPlugin implements IMixinConfigPlugin {
	private record ModuleRule(String moduleName, Predicate<HardOptimizationConfig> enabled, String... conflictingMods) {
	}

	private static final ModuleRule REDSTONE_RULE = new ModuleRule("AlternateCurrentRedstone", cfg -> cfg.enableRedstoneFastPath, "alternate-current");

	private static final Map<String, ModuleRule> MIXIN_RULES = Map.ofEntries(
		Map.entry("MinecraftServerMixin", new ModuleRule("TickProfilerAndScheduler", cfg -> true)),
		Map.entry("LevelMixin", new ModuleRule("ChunkLookupCache", cfg -> cfg.enableChunkLookupCache, "lithium")),
		Map.entry("LevelBlockEntityMixin", new ModuleRule("BlockEntityCompaction", cfg -> cfg.enableBlockEntityCompaction)),
		Map.entry("LevelTicksMixin", new ModuleRule("LevelTicksFastPath", cfg -> cfg.enableLevelTicksFastPath)),
		Map.entry("ShapesMixin", new ModuleRule("ShapesFastPath", cfg -> cfg.enableShapesFastPath, "lithium")),
		Map.entry("ChunkMapMixin", new ModuleRule("ChunkSaveThrottling", cfg -> cfg.enableChunkSaveThrottling, "c2me")),
		Map.entry("EntityGetterMixin", new ModuleRule("EntityCollisionFastPath", cfg -> cfg.enableEntityCollisionFastPath, "lithium")),
		Map.entry("LivingEntityMixin", new ModuleRule("EntityPushFastPath", cfg -> cfg.enableEntityPushFastPath, "lithium")),
		Map.entry("MobMixin", new ModuleRule("AiThrottling", cfg -> cfg.enableAiThrottling)),
		Map.entry("ItemEntityMixin", new ModuleRule("ItemMergeFastPath", cfg -> cfg.enableItemMergeFastPath)),
		Map.entry("ExperienceOrbMixin", new ModuleRule("XpOrbMergeFastPath", cfg -> cfg.enableXpOrbMergeFastPath)),
		Map.entry("AbstractArrowMixin", new ModuleRule("ArrowFastPath", cfg -> cfg.enableArrowFastPath)),
		Map.entry("HopperBlockEntityMixin", new ModuleRule("HopperFastPath", cfg -> cfg.enableHopperFastPath, "lithium")),
		Map.entry("CompressionEncoderMixin", new ModuleRule("NetworkCompressionOptimization", cfg -> cfg.enableNetworkBufferOptimization, "krypton"))
	);

	@Override
	public void onLoad(String mixinPackage) {
		HardOptimizationConfig.get();
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		HardOptimizationConfig cfg = HardOptimizationConfig.get();
		if (mixinClassName.contains(".mixin.redstone.")) {
			return ModCompat.shouldApplyModule(REDSTONE_RULE.moduleName(), REDSTONE_RULE.enabled().test(cfg), REDSTONE_RULE.conflictingMods());
		}
		String simpleName = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
		ModuleRule rule = MIXIN_RULES.get(simpleName);
		if (rule == null) {
			return true;
		}
		return ModCompat.shouldApplyModule(rule.moduleName(), rule.enabled().test(cfg), rule.conflictingMods());
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
}
