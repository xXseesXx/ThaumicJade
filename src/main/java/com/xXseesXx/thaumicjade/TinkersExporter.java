package com.xXseesXx.thaumicjade;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import tconstruct.library.TConstructRegistry;
import tconstruct.library.tools.ToolMaterial;

/**
 * Command to export all Tinkers Construct materials and tool parts with their stats.
 * This includes material properties, tool part definitions, and stat modifiers.
 */
public class TinkersExporter extends CommandBase {

    @Override
    public String getCommandName() {
        return "exporttinkers";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/exporttinkers - Export all Tinkers Construct materials and tool parts to JSON";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2; // Requires OP or cheat mode in single player
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        sender.addChatMessage(
            new ChatComponentText(EnumChatFormatting.YELLOW + "[ThaumicJade] Starting Tinkers Construct export..."));

        try {
            // Collect data in a separate thread to avoid freezing
            Thread exportThread = new Thread(() -> {
                try {
                    File outputFile = exportTinkersData();
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.GREEN + "[ThaumicJade] Export completed! File saved to: "
                                + outputFile.getAbsolutePath()));
                } catch (Exception e) {
                    ThaumicJade.LOG.error("Failed to export Tinkers Construct data", e);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
                }
            });
            exportThread.setName("ThaumicJade-TinkersExport");
            exportThread.start();

        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to start export thread", e);
            sender.addChatMessage(
                new ChatComponentText(EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
        }
    }

    /**
     * Export all Tinkers Construct materials and tool parts to a JSON file.
     *
     * @return The created file
     */
    private File exportTinkersData() throws IOException {
        ThaumicJade.LOG.info("Beginning Tinkers Construct data export");

        // Generate timestamp for this export
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());

        // Get export directory (use same base directory as aspect exports)
        File exportDir = new File(Config.aspectExportPath);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        // Collect all data
        JsonObject rootObject = new JsonObject();
        rootObject.addProperty("exportTimestamp", timestamp);
        rootObject.addProperty("modName", "Tinkers' Construct");
        rootObject.addProperty("dataVersion", "1.0");

        // Export materials
        JsonArray materialsArray = collectMaterials();
        rootObject.add("materials", materialsArray);
        rootObject.addProperty("totalMaterials", materialsArray.size());

        // Export tool parts
        JsonArray toolPartsArray = collectToolParts();
        rootObject.add("toolParts", toolPartsArray);
        rootObject.addProperty("totalToolParts", toolPartsArray.size());

        // Export tools and their recipes
        JsonArray toolsArray = collectTools();
        rootObject.add("tools", toolsArray);
        rootObject.addProperty("totalTools", toolsArray.size());

        ThaumicJade.LOG.info(
            "Collected " + materialsArray
                .size() + " materials, " + toolPartsArray.size() + " tool parts, and " + toolsArray.size() + " tools");

        // Generate filename
        String filename = "tinkers_construct_data_" + timestamp + ".json";
        File outputFile = new File(exportDir, filename);

        // Write to file
        Gson gson = new GsonBuilder().setPrettyPrinting()
            .create();
        try (FileWriter writer = new FileWriter(outputFile)) {
            gson.toJson(rootObject, writer);
        }

        ThaumicJade.LOG.info("Export completed. File written to: " + outputFile.getAbsolutePath());
        return outputFile;
    }

    /**
     * Collect all registered Tinkers Construct materials and their properties.
     */
    private JsonArray collectMaterials() {
        JsonArray materialsArray = new JsonArray();

        try {
            // Access the material map from TConstructRegistry
            Map<Integer, ToolMaterial> materials = TConstructRegistry.toolMaterials;

            if (materials != null) {
                for (Map.Entry<Integer, ToolMaterial> entry : materials.entrySet()) {
                    ToolMaterial material = entry.getValue();
                    if (material != null) {
                        try {
                            JsonObject materialObj = new JsonObject();

                            // Basic properties - using correct field names from ToolMaterial API
                            materialObj.addProperty("materialId", entry.getKey());
                            materialObj.addProperty("materialName", material.materialName);

                            // Localization string
                            if (material.localizationString != null && !material.localizationString.isEmpty()) {
                                materialObj.addProperty("localizationString", material.localizationString);
                            }

                            // Tool stats - using correct field names
                            materialObj.addProperty("durability", material.durability);
                            materialObj.addProperty("miningSpeed", material.toolSpeed());
                            materialObj.addProperty("miningLevel", material.harvestLevel);
                            materialObj.addProperty("attack", material.attack);
                            materialObj.addProperty("handleModifier", material.handleModifier);
                            materialObj.addProperty("reinforced", material.reinforced);

                            // Material traits/abilities
                            if (material.ability != null && !material.ability.isEmpty()) {
                                materialObj.addProperty("ability", material.ability);
                            }

                            materialsArray.add(materialObj);

                        } catch (Exception e) {
                            ThaumicJade.LOG.error("Error processing material: " + material.materialName, e);
                        }
                    }
                }
            }

        } catch (Exception e) {
            ThaumicJade.LOG.error("Error collecting materials", e);
        }

        return materialsArray;
    }

    /**
     * Collect all registered tool parts and their properties.
     */
    private JsonArray collectToolParts() {
        JsonArray toolPartsArray = new JsonArray();

        try {
            // Get all materials for cross-referencing
            Map<Integer, ToolMaterial> materials = TConstructRegistry.toolMaterials;

            // Define detailed information about each tool part type
            addToolPartInfo(
                toolPartsArray,
                "pickaxe_head",
                "Pickaxe Head",
                2,
                "Mining head for pickaxes",
                new String[] { "Pickaxe" },
                "Determines mining speed, harvest level, and durability");
            addToolPartInfo(
                toolPartsArray,
                "shovel_head",
                "Shovel Head",
                2,
                "Digging head for shovels",
                new String[] { "Shovel" },
                "Determines mining speed and durability");
            addToolPartInfo(
                toolPartsArray,
                "axe_head",
                "Axe Head",
                2,
                "Chopping head for axes",
                new String[] { "Hatchet" },
                "Determines mining speed and durability");
            addToolPartInfo(
                toolPartsArray,
                "sword_blade",
                "Sword Blade",
                2,
                "Blade for swords",
                new String[] { "Broadsword", "Rapier" },
                "Determines attack damage and durability");
            addToolPartInfo(
                toolPartsArray,
                "wide_guard",
                "Wide Guard",
                1,
                "Guard for swords (wide style)",
                new String[] { "Broadsword" },
                "Provides defense bonus");
            addToolPartInfo(
                toolPartsArray,
                "hand_guard",
                "Hand Guard",
                1,
                "Guard for swords (hand style)",
                new String[] { "Rapier" },
                "Provides defense bonus");
            addToolPartInfo(
                toolPartsArray,
                "crossbar",
                "Crossbar",
                1,
                "Cross guard for swords",
                new String[] { "Longsword" },
                "Provides defense bonus");
            addToolPartInfo(
                toolPartsArray,
                "binding",
                "Binding",
                1,
                "Binding for tools",
                new String[] { "Pickaxe", "Shovel", "Hatchet", "Mattock" },
                "Minor durability modifier");
            addToolPartInfo(
                toolPartsArray,
                "tool_rod",
                "Tool Rod",
                1,
                "Handle for tools",
                new String[] { "Pickaxe", "Shovel", "Hatchet", "Broadsword", "Longsword", "Rapier", "Mattock" },
                "Affects durability via handle modifier");
            addToolPartInfo(
                toolPartsArray,
                "tough_tool_rod",
                "Tough Tool Rod",
                3,
                "Heavy duty handle for large tools",
                new String[] { "Hammer", "Excavator", "Lumber Axe", "Scythe", "Cleaver" },
                "Affects durability via handle modifier");
            addToolPartInfo(
                toolPartsArray,
                "tough_binding",
                "Tough Binding",
                3,
                "Heavy duty binding for large tools",
                new String[] { "Hammer", "Excavator", "Lumber Axe", "Scythe" },
                "Minor durability modifier");
            addToolPartInfo(
                toolPartsArray,
                "large_plate",
                "Large Plate",
                8,
                "Large plate for heavy tools",
                new String[] { "Hammer", "Excavator", "Lumber Axe", "Scythe" },
                "Major durability component");
            addToolPartInfo(
                toolPartsArray,
                "large_sword_blade",
                "Large Sword Blade",
                8,
                "Large blade for cleavers",
                new String[] { "Cleaver" },
                "Determines attack damage and durability");
            addToolPartInfo(
                toolPartsArray,
                "hammer_head",
                "Hammer Head",
                8,
                "Head for hammers (3x3 mining)",
                new String[] { "Hammer" },
                "Determines mining speed, harvest level, and durability");
            addToolPartInfo(
                toolPartsArray,
                "excavator_head",
                "Excavator Head",
                8,
                "Head for excavators (3x3 digging)",
                new String[] { "Excavator" },
                "Determines mining speed and durability");
            addToolPartInfo(
                toolPartsArray,
                "scythe_head",
                "Scythe Head",
                8,
                "Head for scythes (harvest crops)",
                new String[] { "Scythe" },
                "Determines mining speed and durability");
            addToolPartInfo(
                toolPartsArray,
                "broad_axe_head",
                "Broad Axe Head",
                8,
                "Head for lumber axes (3x3 tree chopping)",
                new String[] { "Lumber Axe" },
                "Determines mining speed and durability");
            addToolPartInfo(
                toolPartsArray,
                "arrow_head",
                "Arrow Head",
                1,
                "Head for arrows",
                new String[] { "Arrow" },
                "Determines arrow damage and properties");
            addToolPartInfo(
                toolPartsArray,
                "fletching",
                "Fletching",
                1,
                "Fletching for arrows",
                new String[] { "Arrow" },
                "Affects arrow flight and accuracy");
            addToolPartInfo(
                toolPartsArray,
                "bow_limb",
                "Bow Limb",
                3,
                "Limbs for bows (2 required)",
                new String[] { "Shortbow", "Longbow", "Crossbow" },
                "Determines draw speed and arrow speed");
            addToolPartInfo(
                toolPartsArray,
                "bowstring",
                "Bowstring",
                0,
                "String for bows (non-material)",
                new String[] { "Shortbow", "Longbow", "Crossbow" },
                "Affects arrow modifier (String, Enchanted Fabric, etc.)");
            addToolPartInfo(
                toolPartsArray,
                "sign_head",
                "Sign Head",
                3,
                "Head for battlesigns",
                new String[] { "Battlesign" },
                "Determines attack damage and durability");
            addToolPartInfo(
                toolPartsArray,
                "chisel_head",
                "Chisel Head",
                1,
                "Head for chisels",
                new String[] { "Chisel" },
                "Determines mining speed and durability");
            addToolPartInfo(
                toolPartsArray,
                "pan",
                "Pan",
                3,
                "Pan for frying pans",
                new String[] { "Frying Pan" },
                "Determines attack damage and durability");
            addToolPartInfo(
                toolPartsArray,
                "knife_blade",
                "Knife Blade",
                1,
                "Blade for knives",
                new String[] { "Dagger" },
                "Determines attack damage and durability");
            addToolPartInfo(
                toolPartsArray,
                "full_guard",
                "Full Guard",
                1,
                "Full guard for weapons",
                new String[] { "Dagger" },
                "Provides defense bonus");

            // Add material availability information
            JsonObject materialsInfo = new JsonObject();
            materialsInfo.addProperty("note", "Material Availability");
            materialsInfo.addProperty(
                "description",
                "Each part can be crafted from different materials. The material used determines the final stats.");
            materialsInfo.addProperty("totalMaterialsAvailable", materials != null ? materials.size() : 0);

            JsonArray availableMaterials = new JsonArray();
            if (materials != null) {
                for (Map.Entry<Integer, ToolMaterial> entry : materials.entrySet()) {
                    JsonObject matInfo = new JsonObject();
                    matInfo.addProperty("materialId", entry.getKey());
                    matInfo.addProperty("materialName", entry.getValue().materialName);
                    availableMaterials.add(matInfo);
                }
            }
            materialsInfo.add("availableMaterials", availableMaterials);
            toolPartsArray.add(materialsInfo);

        } catch (Exception e) {
            ThaumicJade.LOG.error("Error collecting tool parts", e);
        }

        return toolPartsArray;
    }

    /**
     * Helper method to add detailed tool part information.
     */
    private void addToolPartInfo(JsonArray toolPartsArray, String partId, String displayName, int materialCost,
        String description, String[] usedInTools, String statEffect) {
        JsonObject partObj = new JsonObject();

        partObj.addProperty("partId", partId);
        partObj.addProperty("displayName", displayName);
        partObj.addProperty("materialCost", materialCost);
        partObj.addProperty("description", description);
        partObj.addProperty("statEffect", statEffect);

        JsonArray toolsArray = new JsonArray();
        for (String tool : usedInTools) {
            toolsArray.add(new com.google.gson.JsonPrimitive(tool));
        }
        partObj.add("usedInTools", toolsArray);

        toolPartsArray.add(partObj);
    }

    /**
     * Collect all tools, their recipes, and stat calculations.
     */
    private JsonArray collectTools() {
        JsonArray toolsArray = new JsonArray();

        try {
            // Mining Tools
            addToolInfo(
                toolsArray,
                "pickaxe",
                "Pickaxe",
                "Basic mining tool",
                new String[] { "pickaxe_head", "tool_rod", "binding" },
                new int[] { 2, 1, 1 },
                "Mining",
                "Durability = head_durability * handle_modifier + rod_durability * 0.1 + binding_durability * 0.1",
                "Mining Speed = head_speed",
                "Harvest Level = head_harvest_level",
                "Attack = head_attack + 1");

            addToolInfo(
                toolsArray,
                "shovel",
                "Shovel",
                "Digging tool",
                new String[] { "shovel_head", "tool_rod" },
                new int[] { 2, 1 },
                "Digging",
                "Durability = head_durability * handle_modifier",
                "Mining Speed = head_speed",
                "Attack = head_attack");

            addToolInfo(
                toolsArray,
                "hatchet",
                "Hatchet",
                "Wood chopping tool",
                new String[] { "axe_head", "tool_rod" },
                new int[] { 2, 1 },
                "Chopping",
                "Durability = head_durability * handle_modifier",
                "Mining Speed = head_speed",
                "Attack = head_attack + 2");

            addToolInfo(
                toolsArray,
                "mattock",
                "Mattock",
                "Multi-purpose tool (shovel + hatchet + hoe)",
                new String[] { "axe_head", "shovel_head", "tool_rod", "binding" },
                new int[] { 2, 2, 1, 1 },
                "Multi-purpose",
                "Durability = (axe_durability + shovel_durability) * handle_modifier * 0.75",
                "Mining Speed = average of head speeds",
                "Attack = axe_attack + 1");

            // Melee Weapons
            addToolInfo(
                toolsArray,
                "broadsword",
                "Broadsword",
                "Basic sword",
                new String[] { "sword_blade", "tool_rod", "wide_guard" },
                new int[] { 2, 1, 1 },
                "Melee",
                "Durability = blade_durability * handle_modifier",
                "Attack = blade_attack + 4",
                "Special: Guard provides defense bonus");

            addToolInfo(
                toolsArray,
                "longsword",
                "Longsword",
                "Two-handed sword with reach",
                new String[] { "sword_blade", "tool_rod", "crossbar" },
                new int[] { 2, 1, 1 },
                "Melee",
                "Durability = blade_durability * handle_modifier",
                "Attack = blade_attack + 4",
                "Special: Extended reach");

            addToolInfo(
                toolsArray,
                "rapier",
                "Rapier",
                "Fast attacking sword with armor pierce",
                new String[] { "sword_blade", "tool_rod", "hand_guard" },
                new int[] { 2, 1, 1 },
                "Melee",
                "Durability = blade_durability * handle_modifier * 0.75",
                "Attack = blade_attack + 2",
                "Special: Armor penetration, faster attack speed");

            addToolInfo(
                toolsArray,
                "dagger",
                "Dagger",
                "Fast, weak melee weapon",
                new String[] { "knife_blade", "tool_rod", "full_guard" },
                new int[] { 1, 1, 1 },
                "Melee",
                "Durability = blade_durability * handle_modifier * 0.5",
                "Attack = blade_attack + 1",
                "Special: Very fast attack speed");

            addToolInfo(
                toolsArray,
                "frying_pan",
                "Frying Pan",
                "Combat tool with knockback",
                new String[] { "pan", "tool_rod" },
                new int[] { 3, 1 },
                "Combat",
                "Durability = pan_durability * handle_modifier",
                "Attack = pan_attack + 3",
                "Special: High knockback, can cook food on hit");

            addToolInfo(
                toolsArray,
                "battlesign",
                "Battlesign",
                "Weapon that uses full block",
                new String[] { "sign_head", "tool_rod" },
                new int[] { 3, 1 },
                "Combat",
                "Durability = sign_durability * handle_modifier",
                "Attack = sign_attack + 4",
                "Special: Can place as sign");

            // Large Tools
            addToolInfo(
                toolsArray,
                "hammer",
                "Hammer",
                "3x3 mining tool",
                new String[] { "hammer_head", "large_plate", "large_plate", "tough_tool_rod" },
                new int[] { 8, 8, 8, 3 },
                "Mining (AOE)",
                "Durability = (head + plate1 + plate2) * handle_modifier",
                "Mining Speed = head_speed * 0.4",
                "Harvest Level = head_harvest_level",
                "Special: Mines 3x3 area");

            addToolInfo(
                toolsArray,
                "excavator",
                "Excavator",
                "3x3 digging tool",
                new String[] { "excavator_head", "large_plate", "large_plate", "tough_binding" },
                new int[] { 8, 8, 8, 3 },
                "Digging (AOE)",
                "Durability = (head + plate1 + plate2) * modifier",
                "Mining Speed = head_speed * 0.28",
                "Special: Digs 3x3 area");

            addToolInfo(
                toolsArray,
                "lumber_axe",
                "Lumber Axe",
                "Tree felling tool",
                new String[] { "broad_axe_head", "large_plate", "large_plate", "tough_binding" },
                new int[] { 8, 8, 8, 3 },
                "Chopping (AOE)",
                "Durability = (head + plate1 + plate2) * modifier",
                "Mining Speed = head_speed * 0.35",
                "Special: Chops entire tree");

            addToolInfo(
                toolsArray,
                "scythe",
                "Scythe",
                "Crop harvesting and AOE melee",
                new String[] { "scythe_head", "tough_tool_rod", "tough_binding", "tough_tool_rod" },
                new int[] { 8, 3, 3, 3 },
                "Harvesting/Melee",
                "Durability = head_durability * handle_modifier",
                "Mining Speed = head_speed",
                "Attack = head_attack + 2",
                "Special: 3x3x3 harvest area");

            addToolInfo(
                toolsArray,
                "cleaver",
                "Cleaver",
                "Heavy weapon with beheading",
                new String[] { "large_sword_blade", "tough_tool_rod", "large_plate", "tough_tool_rod" },
                new int[] { 8, 3, 8, 3 },
                "Melee (Heavy)",
                "Durability = (blade + plate) * handle_modifier",
                "Attack = blade_attack + 8",
                "Special: Beheading effect, bonus damage to unarmored");

            // Ranged Tools
            addToolInfo(
                toolsArray,
                "shortbow",
                "Shortbow",
                "Fast-drawing bow",
                new String[] { "bow_limb", "bow_limb", "bowstring" },
                new int[] { 3, 3, 0 },
                "Ranged",
                "Durability = limb_durability * 2",
                "Draw Speed = limb_draw_speed * 1.2",
                "Arrow Speed = limb_arrow_speed * 1.0",
                "Special: Faster draw, lower power");

            addToolInfo(
                toolsArray,
                "longbow",
                "Longbow",
                "Powerful bow with long range",
                new String[] { "bow_limb", "bow_limb", "bowstring" },
                new int[] { 3, 3, 0 },
                "Ranged",
                "Durability = limb_durability * 2",
                "Draw Speed = limb_draw_speed * 0.83",
                "Arrow Speed = limb_arrow_speed * 1.2",
                "Special: Slower draw, higher power");

            addToolInfo(
                toolsArray,
                "crossbow",
                "Crossbow",
                "High-power ranged weapon",
                new String[] { "bow_limb", "tough_tool_rod", "bow_limb", "bowstring" },
                new int[] { 3, 3, 3, 0 },
                "Ranged",
                "Durability = limb_durability * 2 + rod_durability",
                "Draw Speed = limb_draw_speed * 0.5",
                "Arrow Speed = limb_arrow_speed * 1.5",
                "Special: Very slow reload, highest power");

            addToolInfo(
                toolsArray,
                "arrow",
                "Arrow",
                "Ammunition for bows",
                new String[] { "arrow_head", "tool_rod", "fletching" },
                new int[] { 1, 1, 1 },
                "Ammunition",
                "Durability = head_durability + rod_durability + fletching_durability",
                "Damage = head_attack",
                "Special: Fletching affects accuracy and flight");

            // Utility Tools
            addToolInfo(
                toolsArray,
                "chisel",
                "Chisel",
                "Block carving tool",
                new String[] { "chisel_head", "tool_rod" },
                new int[] { 1, 1 },
                "Utility",
                "Durability = head_durability * handle_modifier",
                "Mining Speed = head_speed",
                "Special: Carves decorative blocks");

        } catch (Exception e) {
            ThaumicJade.LOG.error("Error collecting tools", e);
        }

        return toolsArray;
    }

    /**
     * Helper method to add detailed tool information.
     */
    private void addToolInfo(JsonArray toolsArray, String toolId, String displayName, String description,
        String[] requiredParts, int[] materialCosts, String category, String... statFormulas) {
        JsonObject toolObj = new JsonObject();

        toolObj.addProperty("toolId", toolId);
        toolObj.addProperty("displayName", displayName);
        toolObj.addProperty("description", description);
        toolObj.addProperty("category", category);

        // Recipe information
        JsonObject recipeObj = new JsonObject();
        JsonArray partsArray = new JsonArray();

        int totalCost = 0;
        for (int i = 0; i < requiredParts.length; i++) {
            JsonObject partReq = new JsonObject();
            partReq.addProperty("partType", requiredParts[i]);
            partReq.addProperty("materialCost", materialCosts[i]);
            partsArray.add(partReq);
            totalCost += materialCosts[i];
        }

        recipeObj.add("requiredParts", partsArray);
        recipeObj.addProperty("totalMaterialCost", totalCost);
        toolObj.add("recipe", recipeObj);

        // Stat calculation formulas
        JsonArray statsArray = new JsonArray();
        for (String formula : statFormulas) {
            statsArray.add(new com.google.gson.JsonPrimitive(formula));
        }
        toolObj.add("statCalculations", statsArray);

        toolsArray.add(toolObj);
    }
}
