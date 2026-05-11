package com.gabri.villageroptimizer.optimizers;

import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;

import java.util.Optional;

/**
 * Optimizes villager work behavior through remote work.
 * Villagers can restock without physically moving to their workstation.
 */
public class WorkOptimizer {
    
    /**
     * Optimize work behavior for a villager based on configured interval.
     * 
     * @param villager The villager to optimize
     * @param tick Current tick counter for this villager
     */
    public static void optimize(Villager villager, int tick) {
        int interval = VillagerOptimizerConfig.WORK_INTERVAL.get();
        
        if (interval == 0) {
            // Work optimization disabled - use vanilla behavior
            return;
        } else if (interval == 1) {
            // Vanilla behavior - no optimization
            return;
        } else {
            // Interval-based remote work
            if (tick % interval == 0) {
                performRemoteWork(villager);
            }
        }
    }
    
    /**
     * Perform remote work for a villager.
     * The villager will restock without needing to pathfind to the workstation.
     * 
     * @param villager The villager to optimize
     */
    private static void performRemoteWork(Villager villager) {
        // Check if villager has a job site
        Optional<GlobalPos> jobSite = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        
        if (jobSite.isEmpty()) {
            return; // No job site, nothing to do
        }
        
        // Check if villager needs to restock
        if (!needsRestock(villager)) {
            return;
        }
        
        // Trigger restock without movement
        // The villager's brain will handle the actual restocking
        // We just ensure the memory is set correctly
        villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, jobSite.get());
        
        // Force restock if possible
        try {
            villager.restock();
        } catch (Exception e) {
            // Silently fail if restock method is not accessible
            // The villager will restock naturally on next opportunity
        }
    }
    
    /**
     * Check if a villager needs to restock.
     * 
     * @param villager The villager to check
     * @return true if the villager needs to restock
     */
    private static boolean needsRestock(Villager villager) {
        // Check if any trades need restocking
        return villager.getOffers().stream()
            .anyMatch(offer -> offer.getUses() > 0 && offer.getUses() >= offer.getMaxUses());
    }
    
    /**
     * Check if a villager has a workstation.
     * 
     * @param villager The villager to check
     * @return true if the villager has a workstation
     */
    public static boolean hasWorkstation(Villager villager) {
        return villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isPresent();
    }
    
    /**
     * Get the workstation position for a villager.
     * 
     * @param villager The villager
     * @return The workstation position, or null if none
     */
    public static BlockPos getWorkstationPos(Villager villager) {
        Optional<GlobalPos> jobSite = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
        return jobSite.map(GlobalPos::pos).orElse(null);
    }
}
