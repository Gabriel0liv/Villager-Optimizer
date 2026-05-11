# Villager Optimizer - Implementation Tasks

## Phase 1: Project Setup & Structure

- [x] 1. Setup Gradle project structure
  - [x] 1.1 Create build.gradle with Forge dependencies
  - [x] 1.2 Create gradle.properties with mod metadata
  - [x] 1.3 Create settings.gradle
  - [x] 1.4 Setup source directories (src/main/java, src/main/resources)

- [x] 2. Create mod main class and basic structure
  - [x] 2.1 Create VillagerOptimizer main class with @Mod annotation
  - [x] 2.2 Setup mod event bus
  - [x] 2.3 Create package structure (config, handlers, optimizers, utils)
  - [x] 2.4 Create mods.toml with mod metadata

- [x] 3. Setup Forge configuration system
  - [x] 3.1 Create VillagerOptimizerConfig class
  - [x] 3.2 Define all config options (pathfinding, brain, inventory)
  - [x] 3.3 Setup config file generation
  - [x] 3.4 Add config reload support

## Phase 2: Core Detection & Handler

- [x] 4. Create VillagerDetector utility
  - [x] 4.1 Implement isVillager() for universal detection
  - [x] 4.2 Implement isOptimizable() with config checks
  - [x] 4.3 Add support for exclusion list
  - [x] 4.4 Add logging for detected villager types

- [x] 5. Create VillagerTickHandler
  - [x] 5.1 Subscribe to LivingTickEvent
  - [x] 5.2 Filter for villagers only
  - [x] 5.3 Check config enabled state
  - [x] 5.4 Route to appropriate optimizers
  - [x] 5.5 Add per-villager tick counter tracking

## Phase 3: Pathfinding Optimization

- [x] 6. Create PathfindingOptimizer class
  - [x] 6.1 Implement tick rate reduction
  - [x] 6.2 Implement stationary detection
  - [x] 6.3 Implement POI search optimization
  - [x] 6.4 Add config-based intensity adjustment

- [ ] 7. Test pathfinding optimization
  - [ ] 7.1 Test with vanilla villagers
  - [ ] 7.2 Verify villagers still reach beds
  - [ ] 7.3 Verify villagers still reach workstations
  - [ ] 7.4 Measure performance improvement

## Phase 4: Brain/AI Optimization

- [x] 8. Create BrainOptimizer class
  - [x] 8.1 Implement behavior tick rate reduction
  - [x] 8.2 Implement gossip system optimization
  - [x] 8.3 Implement memory cleanup optimization
  - [x] 8.4 Add safe access to brain components

- [ ] 9. Test brain optimization
  - [ ] 9.1 Verify trades still work
  - [ ] 9.2 Verify villagers still work at stations
  - [ ] 9.3 Verify villagers still restock
  - [ ] 9.4 Measure performance improvement

## Phase 5: Inventory Optimization

- [x] 10. Create InventoryOptimizer class
  - [x] 10.1 Implement food sharing reduction
  - [x] 10.2 Implement breeding check optimization
  - [x] 10.3 Add config-based intervals

- [ ] 11. Test inventory optimization
  - [ ] 11.1 Verify breeding still works
  - [ ] 11.2 Verify food sharing still works
  - [ ] 11.3 Measure performance improvement

## Phase 6: Compatibility & Testing

- [ ] 12. Test with modded villagers
  - [ ] 12.1 Test with MCA (Minecraft Comes Alive) if available
  - [ ] 12.2 Test with Guard Villagers if available
  - [ ] 12.3 Test with Easy Villagers if available
  - [ ] 12.4 Add any problematic types to default exclusion list

- [ ] 13. Performance benchmarking
  - [ ] 13.1 Benchmark with 100 vanilla villagers
  - [ ] 13.2 Benchmark with 500 vanilla villagers
  - [ ] 13.3 Compare TPS before/after
  - [ ] 13.4 Document performance gains

## Phase 7: Polish & Documentation

- [ ] 14. Add logging and monitoring
  - [ ] 14.1 Add startup logging with config summary
  - [ ] 14.2 Add periodic performance stats logging
  - [ ] 14.3 Add debug logging for troubleshooting
  - [ ] 14.4 Add warning logging for failures

- [ ] 15. Create documentation
  - [ ] 15.1 Create README.md with features and usage
  - [ ] 15.2 Document all config options
  - [ ] 15.3 Add performance benchmarks
  - [ ] 15.4 Add compatibility notes

- [ ] 16. Final testing and build
  - [ ] 16.1 Test all optimizations together
  - [ ] 16.2 Test config changes
  - [ ] 16.3 Build final JAR
  - [ ] 16.4 Verify JAR size and dependencies

## Optional Enhancements (Post-MVP)

- [ ]* 17. Add performance commands
  - [ ]* 17.1 Create /villageroptimizer stats command
  - [ ]* 17.2 Show optimized villager count
  - [ ]* 17.3 Show performance savings

- [ ]* 18. Add adaptive optimization
  - [ ]* 18.1 Monitor server TPS
  - [ ]* 18.2 Adjust optimization intensity based on TPS
  - [ ]* 18.3 Add config for TPS thresholds

## Notes

- Focus on Phase 1-6 for MVP
- Phase 7 is polish and can be done incrementally
- Optional enhancements can be added later based on feedback
- Each phase should be tested before moving to next
- Keep commits small and focused on single tasks
