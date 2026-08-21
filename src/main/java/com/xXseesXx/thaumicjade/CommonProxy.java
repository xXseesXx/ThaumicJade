package com.xXseesXx.thaumicjade;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        ThaumicJade.LOG.info("ThaumicJade " + Tags.VERSION + " is loading");
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {
        // Register the aspect export commands
        event.registerServerCommand(new AspectDatabaseExporter());
        ThaumicJade.LOG.info("Registered /exportaspects command");

        event.registerServerCommand(new AspectRegistryExporter());
        ThaumicJade.LOG.info("Registered /exportaspectregistry command");

        event.registerServerCommand(new ResearchExporter());
        ThaumicJade.LOG.info("Registered /exportresearch command");

        event.registerServerCommand(new TinkersExporter());
        ThaumicJade.LOG.info("Registered /exporttinkers command");
    }
}
