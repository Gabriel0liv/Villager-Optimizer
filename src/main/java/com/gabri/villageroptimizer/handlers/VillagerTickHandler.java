package com.gabri.villageroptimizer.handlers;

import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import com.gabri.villageroptimizer.optimizers.*;
import com.gabri.villageroptimizer.utils.VillagerDetector;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles villager tick events and applies interval-based optimizations.
 * Each villager has its own tick counter for independent throttling.
 */
public class VillagerTickHandler {
    
    // Per-villager tick counters
    private final Map<UUID, Integer> tickCounters = new HashMap<>();
    
    @SubscribeEvent
    public void onVillagerTick(LivingEvent.LivingTickEvent event) {
        // Only process on server side
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        
        // Check if entity is a villager
        if (!VillagerDetector.isVillager(event.getEntity())) {
            return;
        }
        
        Villager villager = (Villager) event.getEntity();
        
        // Check if villager should be optimized
        if (!VillagerDetector.isOptimizable(villager)) {
            return;
        }
        
        // Log villager type on first encounter
        VillagerDetector.logVillagerType(villager);
        
        // Get or initialize tick counter for this villager
        UUID id = villager.getUUID();
        int tick = tickCounters.getOrDefault(id, 0) + 1;
        tickCounters.put(id, tick);
        
        // Check if we should skip this tick entirely
        if (shouldSkipTick(villager, tick)) {
            // Cancel the event to prevent vanilla villager tick processing
            event.setCanceled(true);
            return;
        }
        
        // Apply optimizations based on intervals
        optimizePathfinding(villager, tick);
        optimizeBrain(villager, tick);
        optimizeWork(villager, tick);
        optimizeSleep(villager, tick);
        optimizeBreeding(villager, tick);
        optimizeFoodShare(villager, tick);
        
        // Clean up removed villagers periodically
        if (tick % 1200 == 0) { // Every minute
            cleanupRemovedVillagers();
        }
    }
    
    /**
     * Determine if we should skip this villager's tick entirely.
     * This is the most aggressive optimization - completely skipping the tick.
     */
    private boolean shouldSkipTick(Villager villager, int tick) {
        // Get the smallest interval (most frequent check)
        int pathInterval = VillagerOptimizerConfig.PATHFINDING_INTERVAL.get();
        int brainInterval = VillagerOptimizerConfig.BRAIN_INTERVAL.get();
        int workInterval = VillagerOptimizerConfig.WORK_INTERVAL.get();
        int sleepInterval = VillagerOptimizerConfig.SLEEP_INTERVAL.get();
        int breedingInterval = VillagerOptimizerConfig.BREEDING_INTERVAL.get();
        int foodInterval = VillagerOptimizerConfig.FOOD_SHARE_INTERVAL.get();
        
        // Find the minimum interval (most frequent)
        int minInterval = Math.min(pathInterval > 0 ? pathInterval : Integer.MAX_VALUE,
                         Math.min(brainInterval,
                         Math.min(workInterval,
                         Math.min(sleepInterval,
                         Math.min(breedingInterval, foodInterval)))));
        
        // If all intervals are very high, we can skip most ticks
        if (minInterval > 20) { // More than 1 second
            // Only process every minInterval ticks
            return tick % minInterval != 0;
        }
        
        return false;
    }
    
    private void optimizePathfinding(Villager villager, int tick) {
        PathfindingOptimizer.optimize(villager, tick);
    }
    
    private void optimizeBrain(Villager villager, int tick) {
        BrainOptimizer.optimize(villager, tick);
    }
    
    private void optimizeWork(Villager villager, int tick) {
        WorkOptimizer.optimize(villager, tick);
    }
    
    private void optimizeSleep(Villager villager, int tick) {
        SleepOptimizer.optimize(villager, tick);
    }
    
    private void optimizeBreeding(Villager villager, int tick) {
        BreedingOptimizer.optimize(villager, tick);
    }
    
    private void optimizeFoodShare(Villager villager, int tick) {
        BreedingOptimizer.optimizeFoodSharing(villager, tick);
    }
    
    /**
     * Clean up tick counters for removed villagers to prevent memory leaks.
     */
    private void cleanupRemovedVillagers() {
        tickCounters.entrySet().removeIf(entry -> {
            // Remove entries older than 5 minutes (6000 ticks)
            return entry.getValue() > 6000;
        });
    }
}
