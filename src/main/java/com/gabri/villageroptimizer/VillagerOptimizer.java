package com.gabri.villageroptimizer;

import com.gabri.villageroptimizer.commands.VillagerOptimizerCommands;
import com.gabri.villageroptimizer.config.VillagerOptimizerConfig;
import com.gabri.villageroptimizer.handlers.VillagerTickHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Villager Optimizer - Server-side mod to optimize villager performance
 * through interval-based throttling of pathfinding, AI, and other behaviors.
 */
@Mod(VillagerOptimizer.MOD_ID)
public class VillagerOptimizer {
    
    public static final String MOD_ID = "villageroptimizer";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    
    public VillagerOptimizer() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        
        // Register config
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, VillagerOptimizerConfig.SPEC);
        
        // Register setup
        modEventBus.addListener(this::commonSetup);
        
        // Register to Forge event bus
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new VillagerTickHandler());
        
        LOGGER.info("Villager Optimizer initialized");
    }
    
    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Villager Optimizer common setup");
    }
    
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Villager Optimizer starting on server");
        LOGGER.info("Configuration:");
        LOGGER.info("  Pathfinding interval: {} ticks", VillagerOptimizerConfig.PATHFINDING_INTERVAL.get());
        LOGGER.info("  Brain interval: {} ticks", VillagerOptimizerConfig.BRAIN_INTERVAL.get());
        LOGGER.info("  Work interval: {} ticks", VillagerOptimizerConfig.WORK_INTERVAL.get());
        LOGGER.info("  Sleep interval: {} ticks", VillagerOptimizerConfig.SLEEP_INTERVAL.get());
        LOGGER.info("  Breeding interval: {} ticks", VillagerOptimizerConfig.BREEDING_INTERVAL.get());
        LOGGER.info("  Food share interval: {} ticks", VillagerOptimizerConfig.FOOD_SHARE_INTERVAL.get());
    }
    
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        VillagerOptimizerCommands.register(event.getDispatcher());
        LOGGER.info("Registered Villager Optimizer commands");
    }
}
