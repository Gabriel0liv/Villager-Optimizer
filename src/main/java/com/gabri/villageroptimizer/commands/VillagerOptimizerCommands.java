package com.gabri.villageroptimizer.commands;

import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * Commands for Villager Optimizer mod.
 * Provides /villageroptimizer (alias: /vo) commands for stats, reload, and configuration.
 */
public class VillagerOptimizerCommands {
    
    // Track villager counts per dimension
    private static final Map<ResourceKey<Level>, Integer> villagerCounts = new HashMap<>();
    
    /**
     * Register all commands.
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("villageroptimizer")
                .requires(source -> source.hasPermission(2)) // Operator level
                .then(Commands.literal("stats")
                    .executes(VillagerOptimizerCommands::executeStats)
                    .then(Commands.argument("dimension", StringArgumentType.string())
                        .executes(VillagerOptimizerCommands::executeStatsForDimension)
                    )
                )
                .then(Commands.literal("reload")
                    .executes(VillagerOptimizerCommands::executeReload)
                )
                .then(Commands.literal("set")
                    .then(Commands.literal("pathfinding")
                        .then(Commands.argument("value", IntegerArgumentType.integer(0, 10000))
                            .suggests((context, builder) -> {
                                builder.suggest("0");
                                builder.suggest("1");
                                builder.suggest("20");
                                builder.suggest("40");
                                builder.suggest("100");
                                builder.suggest("200");
                                return builder.buildFuture();
                            })
                            .executes(ctx -> executeSet(ctx, "pathfinding"))
                        )
                    )
                    .then(Commands.literal("brain")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 10000))
                            .suggests((context, builder) -> {
                                builder.suggest("1");
                                builder.suggest("20");
                                builder.suggest("40");
                                builder.suggest("100");
                                return builder.buildFuture();
                            })
                            .executes(ctx -> executeSet(ctx, "brain"))
                        )
                    )
                    .then(Commands.literal("work")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 10000))
                            .suggests((context, builder) -> {
                                builder.suggest("1");
                                builder.suggest("100");
                                builder.suggest("200");
                                builder.suggest("400");
                                return builder.buildFuture();
                            })
                            .executes(ctx -> executeSet(ctx, "work"))
                        )
                    )
                    .then(Commands.literal("sleep")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 10000))
                            .suggests((context, builder) -> {
                                builder.suggest("1");
                                builder.suggest("100");
                                builder.suggest("200");
                                builder.suggest("400");
                                return builder.buildFuture();
                            })
                            .executes(ctx -> executeSet(ctx, "sleep"))
                        )
                    )
                    .then(Commands.literal("breeding")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 10000))
                            .suggests((context, builder) -> {
                                builder.suggest("1");
                                builder.suggest("200");
                                builder.suggest("400");
                                builder.suggest("600");
                                return builder.buildFuture();
                            })
                            .executes(ctx -> executeSet(ctx, "breeding"))
                        )
                    )
                    .then(Commands.literal("food")
                        .then(Commands.argument("value", IntegerArgumentType.integer(1, 10000))
                            .suggests((context, builder) -> {
                                builder.suggest("1");
                                builder.suggest("100");
                                builder.suggest("200");
                                builder.suggest("400");
                                return builder.buildFuture();
                            })
                            .executes(ctx -> executeSet(ctx, "food"))
                        )
                    )
                )
        );
        
        // Register alias
        dispatcher.register(
            Commands.literal("vo")
                .requires(source -> source.hasPermission(2))
                .redirect(dispatcher.getRoot().getChild("villageroptimizer"))
        );
    }
    
    /**
     * Execute /vo stats command.
     */
    private static int executeStats(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        // Count villagers in all dimensions
        int totalVillagers = 0;
        Map<ResourceKey<Level>, Integer> counts = new HashMap<>();
        
        for (ServerLevel level : source.getServer().getAllLevels()) {
            int count = 0;
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof Villager) {
                    count++;
                }
            }
            counts.put(level.dimension(), count);
            totalVillagers += count;
        }
        
        // Make final for lambda
        final int finalTotalVillagers = totalVillagers;
        
        // Display stats
        source.sendSuccess(() -> Component.literal("=== Villager Optimizer Stats ===")
            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        
        source.sendSuccess(() -> Component.literal("Total Villagers: " + finalTotalVillagers)
            .withStyle(ChatFormatting.GREEN), false);
        
        for (Map.Entry<ResourceKey<Level>, Integer> entry : counts.entrySet()) {
            String dimName = entry.getKey().location().toString();
            int count = entry.getValue();
            source.sendSuccess(() -> Component.literal("  " + dimName + ": " + count)
                .withStyle(ChatFormatting.GRAY), false);
        }
        
        source.sendSuccess(() -> Component.literal(""), false);
        source.sendSuccess(() -> Component.literal("Current Settings:")
            .withStyle(ChatFormatting.YELLOW), false);
        
        displaySetting(source, "Pathfinding", VillagerOptimizerConfig.PATHFINDING_INTERVAL.get());
        displaySetting(source, "Brain", VillagerOptimizerConfig.BRAIN_INTERVAL.get());
        displaySetting(source, "Work", VillagerOptimizerConfig.WORK_INTERVAL.get());
        displaySetting(source, "Sleep", VillagerOptimizerConfig.SLEEP_INTERVAL.get());
        displaySetting(source, "Breeding", VillagerOptimizerConfig.BREEDING_INTERVAL.get());
        displaySetting(source, "Food Share", VillagerOptimizerConfig.FOOD_SHARE_INTERVAL.get());
        
        return 1;
    }
    
    /**
     * Execute /vo stats <dimension> command.
     */
    private static int executeStatsForDimension(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String dimensionName = StringArgumentType.getString(context, "dimension");
        
        // Find the dimension
        ServerLevel level = null;
        for (ServerLevel serverLevel : source.getServer().getAllLevels()) {
            if (serverLevel.dimension().location().toString().contains(dimensionName)) {
                level = serverLevel;
                break;
            }
        }
        
        if (level == null) {
            source.sendFailure(Component.literal("Dimension not found: " + dimensionName)
                .withStyle(ChatFormatting.RED));
            return 0;
        }
        
        // Count villagers in this dimension
        int count = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Villager) {
                count++;
            }
        }
        
        String finalDimName = level.dimension().location().toString();
        int finalCount = count;
        source.sendSuccess(() -> Component.literal("Villagers in " + finalDimName + ": " + finalCount)
            .withStyle(ChatFormatting.GREEN), false);
        
        return 1;
    }
    
    /**
     * Execute /vo reload command.
     */
    private static int executeReload(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        // Reload config
        VillagerOptimizerConfig.reload();
        
        source.sendSuccess(() -> Component.literal("Villager Optimizer configuration reloaded!")
            .withStyle(ChatFormatting.GREEN), true);
        
        return 1;
    }
    
    /**
     * Execute /vo set <category> <value> command.
     */
    private static int executeSet(CommandContext<CommandSourceStack> context, String category) {
        CommandSourceStack source = context.getSource();
        int value = IntegerArgumentType.getInteger(context, "value");
        
        // Set config value
        boolean success = setConfigValue(category, value);
        
        if (success) {
            String displayValue = getDisplayValue(value);
            source.sendSuccess(() -> Component.literal("Set " + category + " interval to " + displayValue)
                .withStyle(ChatFormatting.GREEN), true);
        } else {
            source.sendFailure(Component.literal("Failed to set " + category + " interval")
                .withStyle(ChatFormatting.RED));
        }
        
        return success ? 1 : 0;
    }
    
    /**
     * Set config value for a category.
     */
    private static boolean setConfigValue(String category, int value) {
        try {
            switch (category.toLowerCase()) {
                case "pathfinding" -> VillagerOptimizerConfig.PATHFINDING_INTERVAL.set(value);
                case "brain" -> VillagerOptimizerConfig.BRAIN_INTERVAL.set(value);
                case "work" -> VillagerOptimizerConfig.WORK_INTERVAL.set(value);
                case "sleep" -> VillagerOptimizerConfig.SLEEP_INTERVAL.set(value);
                case "breeding" -> VillagerOptimizerConfig.BREEDING_INTERVAL.set(value);
                case "food" -> VillagerOptimizerConfig.FOOD_SHARE_INTERVAL.set(value);
                default -> {
                    return false;
                }
            }
            VillagerOptimizerConfig.save();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get display value for an interval.
     */
    private static String getDisplayValue(int value) {
        if (value == 0) {
            return "disabled";
        } else if (value == 1) {
            return "vanilla (1 tick)";
        } else {
            double seconds = value / 20.0;
            return value + " ticks (" + String.format("%.1f", seconds) + "s)";
        }
    }
    
    /**
     * Display a setting in the stats output.
     */
    private static void displaySetting(CommandSourceStack source, String name, int value) {
        String displayValue = getDisplayValue(value);
        source.sendSuccess(() -> Component.literal("  " + name + ": " + displayValue)
            .withStyle(ChatFormatting.GRAY), false);
    }
}
