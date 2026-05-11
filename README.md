# Villager Optimizer

Villager Optimizer is an advanced server-side utility for Minecraft Forge designed to mitigate the significant performance impact of villager entities in large-scale environments. By implementing intelligent tick-based throttling across various AI subsystems, the mod drastically reduces the server's Milliseconds Per Tick (MSPT) without compromising the core mechanics of villager trading, breeding, or work cycles.

## Core Functionalities

### Dynamic AI Throttling
The mod replaces the high-frequency vanilla processing of villager behaviors with a sophisticated interval-based system. Each AI subsystem is managed independently, allowing for granular control over performance impact:

*   **Brain Processing:** Optimizes the general "thought" process of villagers, reducing the frequency of decision-making checks.
*   **Pathfinding Optimization:** Intelligently throttles pathfinding recalculations, which are one of the primary causes of server lag in confined spaces (e.g., trading halls).
*   **Work & Restock Cycles:** Regulates how often villagers interact with workstations and replenish their trades.
*   **Sleep & Rest Logic:** Streamlines the bed-finding and sleeping routines to prevent unnecessary navigation updates.
*   **Social & Breeding Behaviors:** Manages the intervals for breeding attempts and food sharing between entities.

### Technical Efficiency
*   **MSPT Reduction:** Specifically engineered for servers with high entity counts, providing a noticeable increase in stability and TPS.
*   **Configurable Persistence:** All optimizations are applied through a robust configuration system, allowing server administrators to fine-tune intervals based on their specific needs.
*   **Intelligent Detection:** Features a detection system that automatically identifies and manages villagers based on their state and proximity to performance-critical areas.

## Usage & Configuration

Villager Optimizer is designed to work "out of the box" with carefully selected default values that provide a significant performance boost while maintaining a vanilla-like feel.

### Configuration Intervals (Default Values)
Administrators can adjust these values in the server configuration file (`config/villageroptimizer-server.toml`):

| Optimization | Default Interval | Description |
| :--- | :--- | :--- |
| **Pathfinding** | 100 Ticks (5s) | Frequency of path recalculation. |
| **Brain/AI** | 40 Ticks (2s) | General behavior processing rate. |
| **Work/Restock** | 200 Ticks (10s) | Workstation interaction frequency. |
| **Sleep** | 200 Ticks (10s) | Bed-finding and rest logic frequency. |
| **Breeding** | 400 Ticks (20s) | Frequency of breeding condition checks. |
| **Food Share** | 200 Ticks (10s) | Interval for inventory sharing between entities. |

### Exclusion System
The mod includes a compatibility list to exclude specific villager types (from other mods) that may require high-frequency ticking to function correctly.

## Technical Specifications

*   **Platform:** Minecraft Forge
*   **Version:** 1.20.1
*   **Environment:** Server-Side (Safe for client use)
*   **Compatibility:** Designed to work alongside other optimization mods without conflict.

## Installation

1. Ensure **Minecraft Forge 1.20.1** is correctly installed.
2. Place the `villager-optimizer` JAR file into the server's `mods` directory.
3. Restart the server to generate the configuration file.
4. (Optional) Adjust the intervals in the configuration file to suit your server's performance profile.

---
**Developed by SatDPhoe**
