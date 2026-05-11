package com.gabri.villageroptimizer.optimizers;

import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Optimizes villager pathfinding through interval-based throttling
 * and stationary detection.
 */
public class PathfindingOptimizer {
    
    // Track last positions for stationary detection
    private static final Map<UUID, Vec3> lastPositions = new HashMap<>();
    private static final double STATIONARY_THRESHOLD = 0.1; // blocks
    
    /**
     * Optimize pathfinding for a villager based on configured interval.
     * 
     * @param villager The villager to optimize
     * @param tick Current tick counter for this villager
     */
    public static void optimize(Villager villager, int tick) {
        int interval = VillagerOptimizerConfig.PATHFINDING_INTERVAL.get();
        
        if (interval == 0) {
            // Pathfinding completely disabled
            disablePathfinding(villager);
        } else if (interval == 1) {
            // Vanilla behavior - no optimization
            return;
        } else {
            // Interval-based throttling
            if (tick % interval != 0) {
                // Not this tick - stop pathfinding
                villager.getNavigation().stop();
            }
            // else: allow vanilla pathfinding this tick
        }
    }
    
    /**
     * Completely disable pathfinding for a villager.
     * Villager becomes stationary but can still work/trade/sleep remotely.
     * 
     * @param villager The villager to disable pathfinding for
     */
    private static void disablePathfinding(Villager villager) {
        // Stop all navigation
        villager.getNavigation().stop();
        
        // Set velocity to zero
        villager.setDeltaMovement(Vec3.ZERO);
    }
    
    /**
     * Check if a villager is stationary (hasn't moved significantly).
     * 
     * @param villager The villager to check
     * @return true if the villager is stationary
     */
    public static boolean isStationary(Villager villager) {
        UUID id = villager.getUUID();
        Vec3 currentPos = villager.position();
        Vec3 lastPos = lastPositions.get(id);
        
        if (lastPos == null) {
            lastPositions.put(id, currentPos);
            return false;
        }
        
        double distance = currentPos.distanceTo(lastPos);
        lastPositions.put(id, currentPos);
        
        return distance < STATIONARY_THRESHOLD;
    }
    
    /**
     * Clean up position tracking for removed villagers.
     */
    public static void cleanup() {
        // This will be called periodically from VillagerTickHandler
        // For now, we rely on the tick counter cleanup
    }
}
