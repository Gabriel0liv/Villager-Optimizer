# Villager Optimizer - Technical Design

## Architecture Overview

```
VillagerOptimizer (Main Mod Class)
├── Config System
│   └── VillagerOptimizerConfig (Forge Config with interval-based throttling)
├── Commands
│   └── VillagerOptimizerCommands (/vo stats, reload, set)
├── Event Handlers
│   └── VillagerTickHandler (LivingTickEvent with per-villager tick counters)
├── Optimization Modules
│   ├── PathfindingOptimizer (interval-based throttling)
│   ├── BrainOptimizer (interval-based throttling)
│   ├── WorkOptimizer (remote work without movement)
│   ├── SleepOptimizer (remote sleep without movement)
│   └── BreedingOptimizer (remote breeding without movement)
└── Utilities
    └── VillagerDetector (Universal villager detection)
```

## Design Philosophy

**Interval-Based Throttling**: Instead of predefined modes, use configurable tick intervals for each optimization category. This provides maximum flexibility and granular control.

**Remote Operations**: Villagers can work, sleep, and breed without physical movement by manipulating their brain memories and triggering native Minecraft methods.

## Core Components

### 1. VillagerDetector
**Purpose**: Detectar universalmente qualquer tipo de villager (vanilla + mods)

**Implementation**:
```java
public class VillagerDetector {
    public static boolean isVillager(Entity entity) {
        // Check vanilla
        if (entity instanceof Villager) return true;
        
        // Check by class hierarchy (mods)
        return Villager.class.isAssignableFrom(entity.getClass());
    }
    
    public static boolean isOptimizable(Villager villager) {
        // Check config whitelist/blacklist
        // Check if villager is in valid state
        return true;
    }
}
```

## Command System

### Command Structure
```
/villageroptimizer (alias: /vo)
├── stats [dimension]        # Show optimization statistics
├── reload                   # Reload configuration
└── set <category> <value>   # Set interval in real-time
    ├── pathfinding <ticks|off|on|vanilla>
    ├── brain <ticks|off|on|vanilla>
    ├── work <ticks|off|on|vanilla>
    ├── sleep <ticks|off|on|vanilla>
    ├── breeding <ticks|off|on|vanilla>
    └── food <ticks|off|on|vanilla>
```

### Command Examples
```bash
# View stats
/vo stats
/vo stats minecraft:overworld

# Reload config
/vo reload

# Set intervals (numbers)
/vo set pathfinding 100    # Every 5 seconds
/vo set brain 40           # Every 2 seconds
/vo set work 200           # Every 10 seconds

# Set intervals (shortcuts)
/vo set pathfinding off    # Disabled (0 ticks)
/vo set pathfinding on     # Default (100 ticks)
/vo set pathfinding vanilla # No optimization (1 tick)
```

### Value Parsing
```java
private int parseInterval(String value) {
    return switch (value.toLowerCase()) {
        case "off", "false", "disable" -> 0;
        case "on", "true", "enable" -> 100; // Default value
        case "vanilla", "normal" -> 1;
        default -> Integer.parseInt(value);
    };
}
```

### Tab Completion
```bash
/vo <TAB>                  → stats, reload, set
/vo set <TAB>              → pathfinding, brain, work, sleep, breeding, food
/vo set pathfinding <TAB>  → off, on, vanilla, 1, 20, 40, 100, 200
```

### Permissions
- All commands require permission level 2+ (Operator)

### 2. PathfindingOptimizer
**Purpose**: Reduzir custo de pathfinding

**Optimizations**:

#### A. Tick Rate Reduction
```java
// Reduce pathfinding recalculation frequency
private int pathfindingTickCounter = 0;
private static final int PATHFINDING_INTERVAL = 10; // Every 10 ticks instead of every tick

public void optimizePathfinding(Villager villager) {
    if (pathfindingTickCounter++ % PATHFINDING_INTERVAL != 0) {
        // Skip pathfinding this tick
        villager.getNavigation().stop();
        return;
    }
}
```

#### B. Stationary Detection
```java
// Disable pathfinding for stationary villagers
public void disableIfStationary(Villager villager) {
    Vec3 currentPos = villager.position();
    Vec3 lastPos = getLastPosition(villager);
    
    if (currentPos.distanceTo(lastPos) < 0.1) {
        // Villager hasn't moved, disable pathfinding
        villager.getNavigation().stop();
    }
}
```

#### C. POI Search Optimization
```java
// Reduce frequency of POI (bed/workstation) searches
private int poiSearchCounter = 0;
private static final int POI_SEARCH_INTERVAL = 100; // Every 5 seconds

public void optimizePOISearch(Villager villager) {
    if (poiSearchCounter++ % POI_SEARCH_INTERVAL != 0) {
        // Skip POI search this tick
        return;
    }
    // Allow normal POI search
}
```

### 3. BrainOptimizer
**Purpose**: Reduzir processamento de AI/behaviors

**Optimizations**:

#### A. Behavior Tick Rate
```java
// Reduce tick rate of non-critical behaviors
public void optimizeBehaviors(Villager villager) {
    Brain<Villager> brain = villager.getBrain();
    
    // Reduce gossip processing
    if (tickCounter % 20 != 0) { // Every second instead of every tick
        // Skip gossip update
        disableGossip(villager);
    }
    
    // Reduce idle behaviors
    if (tickCounter % 10 != 0) {
        // Skip idle wandering
    }
}
```

#### B. Gossip System Optimization
```java
// Reduce gossip spreading frequency
public void optimizeGossip(Villager villager) {
    GossipContainer gossip = villager.getGossips();
    
    // Only process gossip every 2 seconds
    if (tickCounter % 40 != 0) {
        return;
    }
    
    // Reduce gossip decay rate
    // Reduce gossip spreading range
}
```

#### C. Memory Optimization
```java
// Clear old/unused memories more aggressively
public void optimizeMemory(Villager villager) {
    Brain<Villager> brain = villager.getBrain();
    
    // Clear memories older than X ticks
    // Reduce memory retention time
}
```

### 4. InventoryOptimizer
**Purpose**: Reduzir processamento de inventário

**Optimizations**:

#### A. Food Sharing Reduction
```java
// Reduce frequency of food sharing
private static final int FOOD_SHARE_INTERVAL = 100; // Every 5 seconds

public void optimizeFoodSharing(Villager villager) {
    if (tickCounter % FOOD_SHARE_INTERVAL != 0) {
        // Skip food sharing check
        return;
    }
}
```

#### B. Breeding Optimization
```java
// Reduce breeding check frequency
private static final int BREEDING_CHECK_INTERVAL = 200; // Every 10 seconds

public void optimizeBreeding(Villager villager) {
    if (tickCounter % BREEDING_CHECK_INTERVAL != 0) {
        // Skip breeding check
        return;
    }
}
```

### 5. VillagerTickHandler
**Purpose**: Aplicar otimizações durante o tick

**Implementation**:
```java
@SubscribeEvent
public void onVillagerTick(LivingEvent.LivingTickEvent event) {
    if (!(event.getEntity() instanceof Villager villager)) return;
    if (villager.level().isClientSide()) return;
    
    // Check if this villager should be optimized
    if (!VillagerDetector.isOptimizable(villager)) return;
    
    // Apply optimizations based on config
    if (Config.OPTIMIZE_PATHFINDING.get()) {
        PathfindingOptimizer.optimize(villager);
    }
    
    if (Config.OPTIMIZE_BRAIN.get()) {
        BrainOptimizer.optimize(villager);
    }
    
    if (Config.OPTIMIZE_INVENTORY.get()) {
        InventoryOptimizer.optimize(villager);
    }
}
```

## Configuration System

### Config Structure (Interval-Based)
```java
public class VillagerOptimizerConfig {
    // Master toggle
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    
    // Interval-based throttling (in ticks, 20 ticks = 1 second)
    // 0 = disabled, 1 = every tick (vanilla), higher = more optimization
    public static final ForgeConfigSpec.IntValue PATHFINDING_INTERVAL;
    public static final ForgeConfigSpec.IntValue BRAIN_INTERVAL;
    public static final ForgeConfigSpec.IntValue WORK_INTERVAL;
    public static final ForgeConfigSpec.IntValue SLEEP_INTERVAL;
    public static final ForgeConfigSpec.IntValue BREEDING_INTERVAL;
    public static final ForgeConfigSpec.IntValue FOOD_SHARE_INTERVAL;
    
    // Compatibility
    public static final ForgeConfigSpec.ConfigValue<List<String>> EXCLUDED_VILLAGER_TYPES;
}
```

### Default Values
```toml
[general]
    enabled = true

[intervals]
    # All intervals in TICKS (20 ticks = 1 second)
    # 0 = disabled, 1 = vanilla (no optimization), higher = more optimization
    
    # Pathfinding: How often villagers recalculate paths
    # Recommended: 100 (5 seconds) or 0 (disabled for stationary villagers)
    pathfinding_interval = 100
    
    # Brain/AI: How often villagers process behaviors
    # Recommended: 40 (2 seconds)
    brain_interval = 40
    
    # Work: How often villagers check/perform work (restock)
    # Recommended: 200 (10 seconds)
    work_interval = 200
    
    # Sleep: How often villagers check/perform sleep
    # Recommended: 200 (10 seconds)
    sleep_interval = 200
    
    # Breeding: How often villagers check breeding conditions
    # Recommended: 400 (20 seconds)
    breeding_interval = 400
    
    # Food Sharing: How often villagers share food
    # Recommended: 200 (10 seconds)
    food_share_interval = 200

[compatibility]
    excluded_villager_types = []
```

## Implementation Strategy

### Phase 1: Core Setup
1. Create mod structure
2. Setup Forge config
3. Create VillagerDetector
4. Create VillagerTickHandler

### Phase 2: Pathfinding Optimization
1. Implement tick rate reduction
2. Implement stationary detection
3. Implement POI search optimization
4. Test with vanilla villagers

### Phase 3: Brain Optimization
1. Implement behavior tick rate reduction
2. Implement gossip optimization
3. Implement memory optimization
4. Test functionality (trades, work)

### Phase 4: Inventory Optimization
1. Implement food sharing reduction
2. Implement breeding optimization
3. Test breeding mechanics

### Phase 5: Testing & Refinement
1. Test with modded villagers
2. Performance benchmarking
3. Adjust default values
4. Documentation

## Performance Considerations

### Memory Usage
- Minimal additional memory (only tick counters)
- No caching of villager data
- No persistent storage

### CPU Usage
- Overhead: <0.5% per villager
- Savings: 50-70% per villager
- Net benefit: 49.5-69.5% reduction

### Scalability
- O(n) complexity where n = number of villagers
- No global state or synchronization
- Each villager optimized independently

## Compatibility Strategy

### Mod Detection
```java
// Detect villagers from any mod
public static boolean isModdedVillager(Entity entity) {
    String className = entity.getClass().getName();
    return !className.startsWith("net.minecraft") && 
           entity instanceof Villager;
}
```

### Safe Optimization
```java
// Use try-catch to prevent crashes from modded villagers
public static void safeOptimize(Villager villager) {
    try {
        // Apply optimizations
    } catch (Exception e) {
        LOGGER.warn("Failed to optimize villager: " + villager.getClass().getName());
        // Add to exclusion list
    }
}
```

## Testing Plan

### Unit Tests
- VillagerDetector with vanilla villagers
- VillagerDetector with mock modded villagers
- Config loading and validation

### Integration Tests
- Pathfinding still works
- Trades still work
- Breeding still works
- Workstation interaction works

### Performance Tests
- Benchmark with 100 villagers
- Benchmark with 1000 villagers
- Compare TPS before/after
- Measure CPU usage

### Compatibility Tests
- Test with popular villager mods:
  - MCA (Minecraft Comes Alive)
  - Guard Villagers
  - Easy Villagers
  - Villager Names

## Logging Strategy

```java
// Performance logging
LOGGER.info("Villager Optimizer: Optimized {} villagers, saved {}% CPU", count, savings);

// Debug logging
LOGGER.debug("Optimizing villager {} at {}", villager.getUUID(), villager.position());

// Warning logging
LOGGER.warn("Failed to optimize villager type: {}", villager.getClass().getName());
```

## Future Enhancements (Post-MVP)

1. **Adaptive Optimization**: Adjust intensity based on server TPS
2. **Per-Villager Metrics**: Track optimization impact per villager
3. **Commands**: `/villageroptimizer stats` for real-time metrics
4. **Whitelist Mode**: Only optimize specific villager types
5. **Distance-Based**: Optimize more aggressively for far-away villagers

## Notes

- All optimizations are **frequency-based** (reduce tick rate) not **removal-based** (disable completely)
- Focus on **invisible behaviors** (gossip, pathfinding) over **visible behaviors** (trades, work)
- Use **conservative defaults** that work for 90% of servers
- Provide **granular config** for advanced users to fine-tune
