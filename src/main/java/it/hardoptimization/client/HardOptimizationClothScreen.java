package it.hardoptimization.client;

import it.hardoptimization.config.HardOptimizationConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Cloth Config screen for {@code config/hardoptimization.json}. Values are written when the screen is saved. */
public final class HardOptimizationClothScreen {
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
        bool(scheduler, entries, "Tick-budgeted scheduler", "Spreads server work across ticks within the MSPT budget.",
                cfg.enableTickBudgetedScheduler, def.enableTickBudgetedScheduler, v -> cfg.enableTickBudgetedScheduler = v);
        scheduler.addEntry(entries.startFloatField(Component.literal("Target MSPT budget"), (float) cfg.targetMsptBudget)
                .setDefaultValue((float) def.targetMsptBudget)
                .setMin(5f)
                .setMax(49f)
                .setTooltip(Component.literal("Milliseconds per tick the server aims to stay under (5 to 49)."))
                .setSaveConsumer(v -> cfg.targetMsptBudget = v)
                .build());
        scheduler.addEntry(entries.startIntField(Component.literal("Worker threads"), cfg.maxWorkerThreads)
                .setDefaultValue(def.maxWorkerThreads)
                .setMin(1)
                .setMax(Math.max(2, Runtime.getRuntime().availableProcessors()))
                .setTooltip(Component.literal("CPU worker threads used by the scheduler."))
                .setSaveConsumer(v -> cfg.maxWorkerThreads = v)
                .build());
        bool(scheduler, entries, "Auto-tuning", "Adjusts the scheduler to the server load.",
                cfg.enableAutoTuning, def.enableAutoTuning, v -> cfg.enableAutoTuning = v);
        bool(scheduler, entries, "AI throttling", "Reduces AI updates for distant or idle mobs.",
                cfg.enableAiThrottling, def.enableAiThrottling, v -> cfg.enableAiThrottling = v);

        ConfigCategory fastPaths = builder.getOrCreateCategory(Component.literal("Fast paths"));
        bool(fastPaths, entries, "Chunk lookup cache", "Caches chunk lookups.",
                cfg.enableChunkLookupCache, def.enableChunkLookupCache, v -> cfg.enableChunkLookupCache = v);
        bool(fastPaths, entries, "Shapes fast path", "Faster block shape checks.",
                cfg.enableShapesFastPath, def.enableShapesFastPath, v -> cfg.enableShapesFastPath = v);
        bool(fastPaths, entries, "Entity collision fast path", "Faster entity collision checks.",
                cfg.enableEntityCollisionFastPath, def.enableEntityCollisionFastPath, v -> cfg.enableEntityCollisionFastPath = v);
        bool(fastPaths, entries, "Entity push fast path", "Faster entity pushing.",
                cfg.enableEntityPushFastPath, def.enableEntityPushFastPath, v -> cfg.enableEntityPushFastPath = v);
        bool(fastPaths, entries, "Item merge fast path", "Faster item stack merging.",
                cfg.enableItemMergeFastPath, def.enableItemMergeFastPath, v -> cfg.enableItemMergeFastPath = v);
        bool(fastPaths, entries, "XP orb merge fast path", "Faster XP orb merging.",
                cfg.enableXpOrbMergeFastPath, def.enableXpOrbMergeFastPath, v -> cfg.enableXpOrbMergeFastPath = v);
        bool(fastPaths, entries, "Arrow fast path", "Faster arrow updates.",
                cfg.enableArrowFastPath, def.enableArrowFastPath, v -> cfg.enableArrowFastPath = v);
        bool(fastPaths, entries, "Hopper fast path", "Faster hopper transfers.",
                cfg.enableHopperFastPath, def.enableHopperFastPath, v -> cfg.enableHopperFastPath = v);
        bool(fastPaths, entries, "Block entity compaction", "Compacts block entity updates.",
                cfg.enableBlockEntityCompaction, def.enableBlockEntityCompaction, v -> cfg.enableBlockEntityCompaction = v);
        bool(fastPaths, entries, "Redstone fast path", "Faster redstone updates.",
                cfg.enableRedstoneFastPath, def.enableRedstoneFastPath, v -> cfg.enableRedstoneFastPath = v);
        bool(fastPaths, entries, "Level ticks fast path", "Faster scheduled tick handling.",
                cfg.enableLevelTicksFastPath, def.enableLevelTicksFastPath, v -> cfg.enableLevelTicksFastPath = v);
        bool(fastPaths, entries, "Chunk save throttling", "Spreads chunk saves over time.",
                cfg.enableChunkSaveThrottling, def.enableChunkSaveThrottling, v -> cfg.enableChunkSaveThrottling = v);
        bool(fastPaths, entries, "Network buffer optimization", "Reduces network buffer allocations.",
                cfg.enableNetworkBufferOptimization, def.enableNetworkBufferOptimization, v -> cfg.enableNetworkBufferOptimization = v);

        ConfigCategory compatibility = builder.getOrCreateCategory(Component.literal("Compatibility"));
        bool(compatibility, entries, "Yield to conflicting mods", "Turns off HardOptimization parts that clash with other mods.",
                cfg.yieldToConflictingMods, def.yieldToConflictingMods, v -> cfg.yieldToConflictingMods = v);

        return builder.build();
    }

    private static void bool(ConfigCategory category, ConfigEntryBuilder entries, String label, String tooltip,
                             boolean value, boolean defaultValue, Consumer<Boolean> save) {
        category.addEntry(entries.startBooleanToggle(Component.literal(label), value)
                .setDefaultValue(defaultValue)
                .setTooltip(Component.literal(tooltip))
                .setSaveConsumer(save)
                .build());
    }
}
