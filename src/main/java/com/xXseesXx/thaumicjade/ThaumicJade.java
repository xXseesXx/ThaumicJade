package com.xXseesXx.thaumicjade;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

@Mod(
    modid = ThaumicJade.MODID,
    version = Tags.VERSION,
    name = "ThaumicJade",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "after:Waila")
public class ThaumicJade {

    public static final String MODID = "thaumicjade";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(
        clientSide = "com.xXseesXx.thaumicjade.ClientProxy",
        serverSide = "com.xXseesXx.thaumicjade.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        // Initialize config
        Config.init(event.getSuggestedConfigurationFile());

        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);

        // Register Waila integration
        FMLInterModComms
            .sendMessage("Waila", "register", "com.xXseesXx.thaumicjade.ThaumicJadeWailaDataProvider.callbackRegister");
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}
