package com.xXseesXx.thaumicjade;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.GuiScreenEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.lib.network.PacketHandler;
import thaumcraft.common.lib.network.playerdata.PacketAspectPlaceToServer;
import thaumcraft.common.lib.research.ResearchManager;
import thaumcraft.common.lib.research.ResearchNoteData;

@SideOnly(Side.CLIENT)
public class ResearchTableOverlayHandler {

    private static final int BUTTON_ID = 99999;
    private GuiButton autoButton = null;
    private GuiScreen currentGui = null;

    // Reflection fields
    private Field noteField = null;
    private Field aspectListField = null;
    private Field playerField = null;
    private Field tileEntityField = null;
    private boolean reflectionInitialized = false;

    @SubscribeEvent
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        String guiClassName = event.gui.getClass()
            .getName();
        String superClassName = event.gui.getClass()
            .getSuperclass()
            .getName();
        System.out.println("[ThaumicJade] GUI opened: " + guiClassName + " extends " + superClassName);

        // Check for vanilla Thaumcraft GUI or Research Tweaks GUI
        boolean isResearchGui = guiClassName.equals("thaumcraft.client.gui.GuiResearchTable")
            || guiClassName.contains("researchtweaks")
            || guiClassName.contains("ResearchTable")
            || guiClassName.contains("ComposableContainerGui");

        if (!isResearchGui) {
            return;
        }

        currentGui = event.gui;

        // Initialize reflection on first GUI open
        if (!reflectionInitialized) {
            initReflection();
        }

        // Add our custom button - center top of GUI
        int x = event.gui.width / 2 - 30; // Center horizontally (button is 60 wide)
        int y = event.gui.height / 2 - 130; // Top of GUI area
        autoButton = new GuiButton(BUTTON_ID, x, y, 60, 20, "Auto");
        event.buttonList.add(autoButton);

        System.out.println("[ThaumicJade] Added auto-research button to GUI: " + guiClassName);
        System.out.println("[ThaumicJade] Button list size: " + event.buttonList.size());
    }

    @SubscribeEvent
    public void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        // Manually draw button if we have one
        if (autoButton != null && currentGui == event.gui) {
            autoButton.drawButton(event.gui.mc, event.mouseX, event.mouseY);
        }
    }

    @SubscribeEvent
    public void onGuiDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (currentGui != null && event.gui == currentGui) {
            // Button rendering is handled by vanilla GUI code
        }
    }

    @SubscribeEvent
    public void onButtonClick(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (event.button.id == BUTTON_ID && currentGui != null) {
            System.out.println("[ThaumicJade] Auto button clicked!");
            tryPlaceAspect();
        }
    }

    @SubscribeEvent
    public void onGuiClosed(GuiScreenEvent.InitGuiEvent.Post event) {
        // Clean up when switching GUIs
        if (currentGui != null && event.gui != currentGui) {
            currentGui = null;
            autoButton = null;
        }
    }

    private void initReflection() {
        try {
            // Use the actual GUI class (might be Research Tweaks, not vanilla)
            Class<?> guiClass = currentGui.getClass();
            System.out.println("[ThaumicJade] Initializing reflection for: " + guiClass.getName());

            // Search for fields in class hierarchy
            noteField = findField(guiClass, "note");
            aspectListField = findField(guiClass, "aspectlist");
            playerField = findField(guiClass, "player");
            tileEntityField = findField(guiClass, "tileEntity");

            if (noteField != null) noteField.setAccessible(true);
            if (aspectListField != null) aspectListField.setAccessible(true);
            if (playerField != null) playerField.setAccessible(true);
            if (tileEntityField != null) tileEntityField.setAccessible(true);

            reflectionInitialized = true;
            System.out.println("[ThaumicJade] Reflection initialized");
        } catch (Exception e) {
            System.err.println("[ThaumicJade] Failed to initialize reflection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Field findField(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // Try superclass
                current = current.getSuperclass();
            }
        }
        System.err.println("[ThaumicJade] Field not found: " + fieldName);
        return null;
    }

    private void tryPlaceAspect() {
        if (currentGui == null) {
            System.out.println("[ThaumicJade] Cannot place aspect: GUI not ready");
            return;
        }

        try {
            // Research Tweaks uses a different architecture - access via tile entity directly
            // Get container from GUI (GuiContainer has inventorySlots field)
            net.minecraft.inventory.Container container = null;
            thaumcraft.common.tiles.TileResearchTable tileEntity = null;
            EntityPlayer player = null;

            // Try to get from GuiContainer
            if (currentGui instanceof net.minecraft.client.gui.inventory.GuiContainer) {
                container = ((net.minecraft.client.gui.inventory.GuiContainer) currentGui).inventorySlots;
                System.out.println(
                    "[ThaumicJade] Got container: " + container.getClass()
                        .getName());

                // Get player first for later use
                player = net.minecraft.client.Minecraft.getMinecraft().thePlayer;

                // Try 1: Find from slot inventories (most reliable for Research Tweaks)
                for (Object slotObj : container.inventorySlots) {
                    net.minecraft.inventory.Slot slot = (net.minecraft.inventory.Slot) slotObj;
                    if (slot.inventory instanceof thaumcraft.common.tiles.TileResearchTable) {
                        tileEntity = (thaumcraft.common.tiles.TileResearchTable) slot.inventory;
                        System.out.println("[ThaumicJade] Found TileResearchTable from slot inventory!");
                        break;
                    }
                }

                // Try 2: Reflection on container fields
                if (tileEntity == null) {
                    for (java.lang.reflect.Field field : container.getClass()
                        .getDeclaredFields()) {
                        field.setAccessible(true);
                        Object value = field.get(container);

                        if (value instanceof thaumcraft.common.tiles.TileResearchTable) {
                            tileEntity = (thaumcraft.common.tiles.TileResearchTable) value;
                            System.out.println("[ThaumicJade] Found TileResearchTable in container field!");
                            break;
                        }
                    }
                }

                // Try 3: Search nearby tile entities
                if (tileEntity == null && player != null) {
                    int px = (int) player.posX;
                    int py = (int) player.posY;
                    int pz = (int) player.posZ;

                    for (int dx = -8; dx <= 8; dx++) {
                        for (int dy = -4; dy <= 4; dy++) {
                            for (int dz = -8; dz <= 8; dz++) {
                                net.minecraft.tileentity.TileEntity te = player.worldObj
                                    .getTileEntity(px + dx, py + dy, pz + dz);
                                if (te instanceof thaumcraft.common.tiles.TileResearchTable) {
                                    tileEntity = (thaumcraft.common.tiles.TileResearchTable) te;
                                    System.out.println("[ThaumicJade] Found TileResearchTable by searching nearby!");
                                    dx = 999; // Break outer loops
                                    dy = 999;
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            if (tileEntity == null) {
                System.err.println("[ThaumicJade] Could not find TileResearchTable");
                return;
            }

            // Get research note from tile entity using reflection
            ResearchNoteData note = null;
            thaumcraft.api.aspects.AspectList aspectList = null;

            try {
                // Try to find and call getData()
                java.lang.reflect.Method getDataMethod = tileEntity.getClass()
                    .getMethod("getData");
                note = (ResearchNoteData) getDataMethod.invoke(tileEntity);
            } catch (Exception e) {
                try {
                    // Try public field 'data'
                    java.lang.reflect.Field dataField = tileEntity.getClass()
                        .getField("data");
                    note = (ResearchNoteData) dataField.get(tileEntity);
                } catch (Exception e2) {
                    System.err.println("[ThaumicJade] Could not get research note: " + e2.getMessage());
                    return;
                }
            }

            try {
                // Try getAspectsWithRoom()
                java.lang.reflect.Method getAspectsMethod = tileEntity.getClass()
                    .getMethod("getAspectsWithRoom");
                aspectList = (thaumcraft.api.aspects.AspectList) getAspectsMethod.invoke(tileEntity);
            } catch (Exception e) {
                try {
                    // Try bonusAspects field (correct field name in TileResearchTable)
                    java.lang.reflect.Field aspectField = tileEntity.getClass()
                        .getField("bonusAspects");
                    aspectList = (thaumcraft.api.aspects.AspectList) aspectField.get(tileEntity);
                    System.out.println("[ThaumicJade] Got aspects from 'bonusAspects' field");
                } catch (Exception e2) {
                    System.err.println("[ThaumicJade] Could not get aspects: " + e2.getMessage());
                    aspectList = new thaumcraft.api.aspects.AspectList();
                }
            }

            if (note == null) {
                System.out.println("[ThaumicJade] No research note in table");
                return;
            }

            if (note.isComplete()) {
                System.out.println("[ThaumicJade] Research already complete!");
                return;
            }

            // Run the solver
            System.out.println("[ThaumicJade] ===== Running Pathfinding Solver =====");

            // Get player's aspect pool (actual stock)
            Map<String, Integer> aspectStock = new HashMap<>();
            try {
                for (Aspect aspect : Aspect.aspects.values()) {
                    if (aspect != null) {
                        int amount = thaumcraft.common.Thaumcraft.proxy.getPlayerKnowledge()
                            .getAspectPoolFor(player.getCommandSenderName(), aspect);
                        if (amount > 0) {
                            aspectStock.put(aspect.getTag(), amount);
                        }
                    }
                }
                System.out.println("[ThaumicJade] Player has " + aspectStock.size() + " aspect types in pool");
            } catch (Exception e) {
                System.err.println("[ThaumicJade] Could not get aspect pool: " + e.getMessage());
            }

            // Also add bonus aspects from the table
            if (aspectList != null && aspectList.getAspects() != null) {
                for (Aspect aspect : aspectList.getAspects()) {
                    if (aspect != null && aspect.getTag() != null) {
                        String tag = aspect.getTag();
                        int bonus = aspectList.getAmount(aspect);
                        aspectStock.put(tag, aspectStock.getOrDefault(tag, 0) + bonus);
                    }
                }
            }

            // Get discovered aspects from player knowledge
            Set<String> discoveredAspects = new HashSet<>();
            try {
                thaumcraft.api.aspects.AspectList discovered = thaumcraft.common.Thaumcraft.proxy.getPlayerKnowledge()
                    .getAspectsDiscovered(player.getCommandSenderName());
                if (discovered != null && discovered.getAspects() != null) {
                    for (Aspect aspect : discovered.getAspects()) {
                        if (aspect != null && aspect.getTag() != null) {
                            discoveredAspects.add(aspect.getTag());
                        }
                    }
                }
                System.out.println("[ThaumicJade] Player has discovered " + discoveredAspects.size() + " aspects");
            } catch (Exception e) {
                System.err.println("[ThaumicJade] Could not get discovered aspects: " + e.getMessage());
                // If we can't get discovered aspects, assume all are discovered
                for (Aspect aspect : Aspect.aspects.values()) {
                    discoveredAspects.add(aspect.getTag());
                }
            }

            PathfindingSolver solver = new PathfindingSolver();
            PathfindingSolver.Solution solution = solver.solve(note, aspectStock, discoveredAspects);

            if (solution == null || solution.placements.isEmpty()) {
                System.err.println("[ThaumicJade] Solver could not find solution!");
                return;
            }

            System.out.println("[ThaumicJade] Solution has " + solution.placements.size() + " placements");

            // Place all aspects from solution
            int placed = 0;
            for (PathfindingSolver.Placement node : solution.placements) {
                String hexKey = node.q + ":" + node.r;

                // Skip if hex already has an aspect (not just if it exists in the map)
                if (note.hexEntries.containsKey(hexKey)) {
                    ResearchManager.HexEntry existing = (ResearchManager.HexEntry) note.hexEntries.get(hexKey);
                    if (existing != null && existing.aspect != null) {
                        System.out.println(
                            "[ThaumicJade] Hex " + hexKey
                                + " already has aspect "
                                + existing.aspect.getTag()
                                + ", skipping");
                        continue;
                    }
                }

                byte hexQ = (byte) node.q;
                byte hexR = (byte) node.r;

                System.out.println("[ThaumicJade] Placing " + node.aspect.getTag() + " at (" + hexQ + "," + hexR + ")");

                // Send packet
                PacketHandler.INSTANCE.sendToServer(
                    new PacketAspectPlaceToServer(
                        player,
                        hexQ,
                        hexR,
                        tileEntity.xCoord,
                        tileEntity.yCoord,
                        tileEntity.zCoord,
                        node.aspect));

                placed++;

                // Small delay between placements to avoid packet flooding
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread()
                        .interrupt();
                }
            }

            System.out.println("[ThaumicJade] Placed " + placed + " aspects!");

        } catch (Exception e) {
            System.err.println("[ThaumicJade] Error in solver: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
