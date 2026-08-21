package com.xXseesXx.thaumicjade;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        // Register keybinding and event handlers
        ThaumicJadeKeybinds.init();
        MinecraftForge.EVENT_BUS.register(new ThaumicJadeTooltipHandler());
        MinecraftForge.EVENT_BUS.register(new ResearchTableOverlayHandler());

        // Register NEI handler
        registerNEIHandler();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        // Initialize NEI integration after all mods are loaded
        ThaumicJadeNEIIntegration.init();
    }

    @cpw.mods.fml.common.Optional.Method(modid = "NotEnoughItems")
    private void registerNEIHandler() {
        try {
            codechicken.nei.api.API.registerRecipeHandler(new ThaumicJadeAspectHandler());
            codechicken.nei.api.API.registerUsageHandler(new ThaumicJadeAspectHandler());
            ThaumicJade.LOG.info("Registered ThaumicJade NEI recipe handler");
        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to register NEI handler: " + e.getMessage());
        }
    }
}
