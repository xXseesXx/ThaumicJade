package com.xXseesXx.thaumicjade;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Optional;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.research.ScanManager;

public class ThaumicJadeNEIIntegration {

    private static Field scannedObjectsField;
    private static String currentUsername;
    private static boolean initialized = false;

    @Optional.Method(modid = "Thaumcraft")
    public static void init() {
        if (!Loader.isModLoaded("Thaumcraft")) {
            ThaumicJade.LOG.info("Thaumcraft not found, NEI integration disabled");
            return;
        }

        try {
            // Get access to the scanned objects map
            scannedObjectsField = Thaumcraft.proxy.getClass()
                .getDeclaredField("scannedObjects");
            scannedObjectsField.setAccessible(true);

            initialized = true;
            ThaumicJade.LOG.info("Successfully initialized Thaumcraft scan integration");
        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to initialize Thaumcraft integration: " + e.getMessage());
            initialized = false;
        }
    }

    @Optional.Method(modid = "Thaumcraft")
    public static void registerAllAspects() {
        if (!initialized || !Config.enableThaumcraftTooltips) {
            return;
        }

        try {
            // Get current username
            currentUsername = getUsername();
            if (currentUsername == null) {
                ThaumicJade.LOG.warn("Could not get username");
                return;
            }

            ThaumicJade.LOG.info("Registering all items with aspects as scanned...");

            // Get the scanned objects map
            @SuppressWarnings("unchecked")
            Map<String, List<String>> scannedObjects = (Map<String, List<String>>) scannedObjectsField
                .get(Thaumcraft.proxy);

            // Get or create the list for this player
            List<String> playerScans = scannedObjects.get(currentUsername);
            if (playerScans == null) {
                playerScans = new ArrayList<>();
                scannedObjects.put(currentUsername, playerScans);
            }

            int registered = 0;

            // Iterate through all registered items
            for (Object obj : Item.itemRegistry) {
                if (obj instanceof Item) {
                    Item item = (Item) obj;

                    try {
                        // Get all metadata variants
                        List<ItemStack> subItems = new ArrayList<>();
                        item.getSubItems(item, null, subItems);

                        if (subItems.isEmpty()) {
                            subItems.add(new ItemStack(item, 1, 0));
                        }

                        for (ItemStack stack : subItems) {
                            if (stack != null) {
                                AspectList aspects = ThaumcraftApiHelper.getObjectAspects(stack);
                                if (aspects != null && aspects.size() > 0) {
                                    // Generate hash for this item and add it to scanned list
                                    int hash = ScanManager.generateItemHash(stack.getItem(), stack.getItemDamage());
                                    String hashStr = "@" + hash;
                                    if (!playerScans.contains(hashStr)) {
                                        playerScans.add(hashStr);
                                        registered++;
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        // Skip items that fail
                    }
                }
            }

            ThaumicJade.LOG.info("Registered " + registered + " new items as scanned");
        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to register aspects: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Optional.Method(modid = "Thaumcraft")
    public static void clearAspects() {
        if (!initialized) {
            return;
        }

        try {
            if (currentUsername == null) {
                return;
            }

            // Get the scanned objects map
            @SuppressWarnings("unchecked")
            Map<String, List<String>> scannedObjects = (Map<String, List<String>>) scannedObjectsField
                .get(Thaumcraft.proxy);

            // Clear only the items we added (would need to track them separately)
            // For now, we just log that we're clearing
            ThaumicJade.LOG.info("Clearing aspect registration (restart required for full reset)");
        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to clear aspects: " + e.getMessage());
        }
    }

    @Optional.Method(modid = "Thaumcraft")
    private static String getUsername() {
        try {
            return net.minecraft.client.Minecraft.getMinecraft().thePlayer.getCommandSenderName();
        } catch (Exception e) {
            return null;
        }
    }
}
