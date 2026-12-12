package it.hardoptimization.client;

import it.hardoptimization.config.HardOptimizationConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Cloth Config screen for {@code config/hardoptimization.json}. Values are written when the screen is saved.
 * Each option has a hover description. The text comes from a translation key with an English fallback,
 * so it is shown in English when no translation is loaded for the game language.
 */
public final class HardOptimizationClothScreen {
    private static final String TIP_PREFIX = "hardoptimization.tooltip.";

    private HardOptimizationClothScreen() {}

    public static Screen create(Screen parent) {
        final HardOptimizationConfig cfg = HardOptimizationConfig.get();
        final HardOptimizationConfig def = new HardOptimizationConfig();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("HardOptimization"))
                .setSavingRunnable(cfg::save);
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory scheduler = builder.getOrCreateCategory(Component.literal("Scheduler"));
        bool(scheduler, entries, "Tick-budgeted scheduler", "scheduler.tick_budgeted",
                "Spreads server work across ticks within the MSPT budget. Off: work runs in the vanilla order.",
                cfg.enableTickBudgetedScheduler, def.enableTickBudgetedScheduler, v -> cfg.enableTickBudgetedScheduler = v);
        scheduler.addEntry(entries.startFloatField(Component.literal("Target MSPT budget"), (float) cfg.targetMsptBudget)
                .setDefaultValue((float) def.targetMsptBudget)
                .setMin(5f)
                .setMax(49f)
                .setTooltip(tip("scheduler.mspt_budget",
                        "Milliseconds per tick the server aims to stay under (5 to 49). Lower means more work is deferred to later ticks. Default 28. Read every tick, so it applies as soon as you save."))
                .setSaveConsumer(v -> cfg.targetMsptBudget = v)
                .build());
        scheduler.addEntry(entries.startIntField(Component.literal("Worker threads"), cfg.maxWorkerThreads)
                .setDefaultValue(def.maxWorkerThreads)
                .setMin(1)
                .setMax(Math.max(2, Runtime.getRuntime().availableProcessors()))
                .setTooltip(tip("scheduler.worker_threads",
                        "CPU worker threads used by the scheduler. More threads can speed up background work on multi-core servers but use more CPU. Default is half the CPU cores."))
                .setSaveConsumer(v -> cfg.maxWorkerThreads = v)
                .build());
        bool(scheduler, entries, "Auto-tuning", "scheduler.auto_tuning",
                "Adjusts the scheduler's budget and work to the current server load. Off: the fixed MSPT budget is always used.",
                cfg.enableAutoTuning, def.enableAutoTuning, v -> cfg.enableAutoTuning = v);
        bool(scheduler, entries, "AI throttling", "scheduler.ai_throttling",
                "Reduces how often distant or idle mobs update their AI. Off: every mob updates its AI every tick.",
                cfg.enableAiThrottling, def.enableAiThrottling, v -> cfg.enableAiThrottling = v);

        ConfigCategory fastPaths = builder.getOrCreateCategory(Component.literal("Fast paths"));
        bool(fastPaths, entries, "Chunk lookup cache", "fast_paths.chunk_lookup_cache",
                "Caches recent chunk lookups so repeated reads of the same chunk skip the full lookup. Same results, less work.",
                cfg.enableChunkLookupCache, def.enableChunkLookupCache, v -> cfg.enableChunkLookupCache = v);
        bool(fastPaths, entries, "Shapes fast path", "fast_paths.shapes",
                "Uses a faster path for block collision shape checks. Same results, less CPU time per check.",
                cfg.enableShapesFastPath, def.enableShapesFastPath, v -> cfg.enableShapesFastPath = v);
        bool(fastPaths, entries, "Entity collision fast path", "fast_paths.entity_collision",
                "Uses a faster path for entity collision checks. Affects all entities that move and collide.",
                cfg.enableEntityCollisionFastPath, def.enableEntityCollisionFastPath, v -> cfg.enableEntityCollisionFastPath = v);
        bool(fastPaths, entries, "Entity push fast path", "fast_paths.entity_push",
                "Uses a faster path when entities push each other, such as in crowds or mob farms.",
                cfg.enableEntityPushFastPath, def.enableEntityPushFastPath, v -> cfg.enableEntityPushFastPath = v);
        bool(fastPaths, entries, "Item merge fast path", "fast_paths.item_merge",
                "Uses a faster path when dropped item stacks of the same kind merge together.",
                cfg.enableItemMergeFastPath, def.enableItemMergeFastPath, v -> cfg.enableItemMergeFastPath = v);
        bool(fastPaths, entries, "XP orb merge fast path", "fast_paths.xp_orb_merge",
                "Uses a faster path when XP orbs merge together near each other.",
                cfg.enableXpOrbMergeFastPath, def.enableXpOrbMergeFastPath, v -> cfg.enableXpOrbMergeFastPath = v);
        bool(fastPaths, entries, "Arrow fast path", "fast_paths.arrow",
                "Uses a faster update path for arrows and other projectiles in flight.",
                cfg.enableArrowFastPath, def.enableArrowFastPath, v -> cfg.enableArrowFastPath = v);
        bool(fastPaths, entries, "Hopper fast path", "fast_paths.hopper",
                "Uses a faster path for hopper item transfers, which helps item-sorting and farm setups.",
                cfg.enableHopperFastPath, def.enableHopperFastPath, v -> cfg.enableHopperFastPath = v);
        bool(fastPaths, entries, "Block entity compaction", "fast_paths.block_entity_compaction",
                "Groups block entity updates so fewer separate update passes run each tick.",
                cfg.enableBlockEntityCompaction, def.enableBlockEntityCompaction, v -> cfg.enableBlockEntityCompaction = v);
        bool(fastPaths, entries, "Redstone fast path", "fast_paths.redstone",
                "Uses a faster path for redstone power and component updates. Helps large redstone builds.",
                cfg.enableRedstoneFastPath, def.enableRedstoneFastPath, v -> cfg.enableRedstoneFastPath = v);
        bool(fastPaths, entries, "Level ticks fast path", "fast_paths.level_ticks",
                "Uses a faster path for scheduled block and fluid ticks, such as pending redstone or water updates.",
                cfg.enableLevelTicksFastPath, def.enableLevelTicksFastPath, v -> cfg.enableLevelTicksFastPath = v);
        bool(fastPaths, entries, "Chunk save throttling", "fast_paths.chunk_save_throttling",
                "Spreads chunk saves over time instead of saving many chunks in one burst. Can reduce lag spikes during autosave.",
                cfg.enableChunkSaveThrottling, def.enableChunkSaveThrottling, v -> cfg.enableChunkSaveThrottling = v);
        bool(fastPaths, entries, "Network buffer optimization", "fast_paths.network_buffer",
                "Reuses network buffers instead of allocating new ones for every packet. Reduces memory churn on busy servers.",
                cfg.enableNetworkBufferOptimization, def.enableNetworkBufferOptimization, v -> cfg.enableNetworkBufferOptimization = v);

        ConfigCategory compatibility = builder.getOrCreateCategory(Component.literal("Compatibility"));
        bool(compatibility, entries, "Yield to conflicting mods", "compatibility.yield_to_conflicting_mods",
                "When another mod changes the same code as HardOptimization, turns off the HardOptimization part that clashes. Recommended on. Off: both run, which can cause crashes or bugs.",
                cfg.yieldToConflictingMods, def.yieldToConflictingMods, v -> cfg.yieldToConflictingMods = v);

        return builder.build();
    }

    private static void bool(ConfigCategory category, ConfigEntryBuilder entries, String label, String tipKey,
                             String tipFallback, boolean value, boolean defaultValue, Consumer<Boolean> save) {
        category.addEntry(entries.startBooleanToggle(Component.literal(label), value)
                .setDefaultValue(defaultValue)
                .setTooltip(tip(tipKey, tipFallback))
                .setSaveConsumer(save)
                .build());
    }

    /** Translated hover text with an English fallback when the key is missing. */
    private static Component tip(String key, String fallback) {
        return Component.translatableWithFallback(TIP_PREFIX + key, fallback);
    }
}
