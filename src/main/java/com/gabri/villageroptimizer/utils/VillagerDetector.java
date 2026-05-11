package com.gabri.villageroptimizer.utils;

import com.gabri.villageroptimizer.VillagerOptimizer;
import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;

import java.util.HashSet;
import java.util.Set;

/**
 * Utility class for detecting and validating villagers.
 * Supports both vanilla and modded villagers through class hierarchy checking.
 */
public class VillagerDetector {
    
    private static final Set<String> LOGGED_TYPES = new HashSet<>();
    
    /**
     * Check if an entity is a villager (vanilla or modded).
     * 
     * @param entity The entity to check
     * @return true if the entity is a villager
     */
    public static boolean isVillager(Entity entity) {
        if (entity == null) return false;
        
        // Check vanilla villager
        if (entity instanceof Villager) {
            return true;
        }
        
        // Check by class hierarchy (for modded villagers)
        return Villager.class.isAssignableFrom(entity.getClass());
    }
    
    /**
     * Check if a villager should be optimized based on config.
     * 
     * @param villager The villager to check
     * @return true if the villager should be optimized
     */
    public static boolean isOptimizable(Villager villager) {
        if (villager == null) return false;
        
        // Check if optimization is enabled
        if (!VillagerOptimizerConfig.ENABLED.get()) {
            return false;
        }
        
        // Check if villager type is excluded
        ResourceLocation entityType = BuiltInRegistries.ENTITY_TYPE.getKey(villager.getType());
        if (entityType != null) {
            String typeString = entityType.toString();
            
            if (VillagerOptimizerConfig.EXCLUDED_VILLAGER_TYPES.get().contains(typeString)) {
                return false;
            }
        }
        
        // Check if villager is in valid state
        if (villager.isRemoved() || !villager.isAlive()) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Log detection of a new villager type (once per type).
     * 
     * @param villager The villager to log
     */
    public static void logVillagerType(Villager villager) {
        String className = villager.getClass().getName();
        
        if (!LOGGED_TYPES.contains(className)) {
            LOGGED_TYPES.add(className);
            
            ResourceLocation entityType = BuiltInRegistries.ENTITY_TYPE.getKey(villager.getType());
            boolean isModded = !className.startsWith("net.minecraft");
            
            VillagerOptimizer.LOGGER.info("Detected {} villager: {} ({})", 
                isModded ? "modded" : "vanilla",
                entityType,
                className
            );
        }
    }
}
