package com.gabri.villageroptimizer.optimizers;

import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;

import java.util.Optional;

/**
 * Optimizes villager sleep behavior through remote sleep.
 * Villagers can sleep without physically moving to their bed.
 */
public class SleepOptimizer {
    
    /**
     * Optimize sleep behavior for a villager based on configured interval.
     * 
     * @param villager The villager to optimize
     * @param tick Current tick counter for this villager
     */
    public static void optimize(Villager villager, int tick) {
        int interval = VillagerOptimizerConfig.SLEEP_INTERVAL.get();
        
        if (interval == 0) {
            // Sleep optimization disabled - use vanilla behavior
            return;
        } else if (interval == 1) {
            // Vanilla behavior - no optimization
            return;
        } else {
            // Interval-based remote sleep
            if (tick % interval == 0) {
                performRemoteSleep(villager);
            }
        }
    }
    
    /**
     * Perform remote sleep for a villager.
     * The villager will sleep without needing to pathfind to the bed.
     * 
     * @param villager The villager to optimize
     */
    private static void performRemoteSleep(Villager villager) {
        // Check if villager has a bed
        Optional<GlobalPos> home = villager.getBrain().getMemory(MemoryModuleType.HOME);
        
        if (home.isEmpty()) {
            return; // No bed, nothing to do
        }
        
        // Check if it's night time (villagers sleep at night)
        long dayTime = villager.level().getDayTime() % 24000;
        boolean isNight = dayTime >= 12541 && dayTime <= 23458;
        
        if (!isNight) {
            return; // Not night time
        }
        
        // Ensure the villager remembers their bed
        villager.getBrain().setMemory(MemoryModuleType.HOME, home.get());
        
        // Set the villager's sleeping position without movement
        // The villager's brain will handle the actual sleep behavior
        BlockPos bedPos = home.get().pos();
        
        // Trigger sleep state by setting the appropriate memory
        // This allows the villager to "sleep" without physically being at the bed
        villager.getBrain().setMemory(MemoryModuleType.LAST_SLEPT, villager.level().getGameTime());
    }
    
    /**
     * Check if a villager has a bed.
     * 
     * @param villager The villager to check
     * @return true if the villager has a bed
     */
    public static boolean hasBed(Villager villager) {
        return villager.getBrain().getMemory(MemoryModuleType.HOME).isPresent();
    }
    
    /**
     * Get the bed position for a villager.
     * 
     * @param villager The villager
     * @return The bed position, or null if none
     */
    public static BlockPos getBedPos(Villager villager) {
        Optional<GlobalPos> home = villager.getBrain().getMemory(MemoryModuleType.HOME);
        return home.map(GlobalPos::pos).orElse(null);
    }
}
