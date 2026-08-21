package com.xXseesXx.thaumicjade;

import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

public class ThaumicJadeKeybinds {

    public static KeyBinding toggleTooltips;
    public static KeyBinding cycleSortMode;

    public static void init() {
        toggleTooltips = new KeyBinding(
            "key.thaumicjade.toggle",
            Keyboard.KEY_NONE, // No default key, user must set it
            "key.categories.thaumicjade");

        cycleSortMode = new KeyBinding(
            "key.thaumicjade.cyclesort",
            Keyboard.KEY_NONE, // No default key, user must set it
            "key.categories.thaumicjade");

        ClientRegistry.registerKeyBinding(toggleTooltips);
        ClientRegistry.registerKeyBinding(cycleSortMode);
        FMLCommonHandler.instance()
            .bus()
            .register(new ThaumicJadeKeybinds());
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (toggleTooltips.isPressed()) {
            Config.enableThaumcraftTooltips = !Config.enableThaumcraftTooltips;
            ThaumicJade.LOG.info("Thaumcraft tooltips " + (Config.enableThaumcraftTooltips ? "enabled" : "disabled"));

            // Register or clear all aspects with NEI when toggle changes
            if (Config.enableThaumcraftTooltips) {
                ThaumicJadeNEIIntegration.registerAllAspects();
            } else {
                ThaumicJadeNEIIntegration.clearAspects();
            }
        }

        if (cycleSortMode.isPressed()) {
            ThaumicJadeAspectHandler.cycleSortMode();
        }
    }
}
