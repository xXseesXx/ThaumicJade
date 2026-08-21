package com.xXseesXx.thaumicjade;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.crafting.CrucibleRecipe;
import thaumcraft.api.crafting.IArcaneRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.api.research.ResearchCategoryList;
import thaumcraft.api.research.ResearchItem;
import thaumcraft.api.research.ResearchPage;

/**
 * Command to export all Thaumcraft research from all mods to various formats.
 * Includes research details, dependencies, recipes, aspect requirements, and minigame data.
 */
public class ResearchExporter extends CommandBase {

    @Override
    public String getCommandName() {
        return "exportresearch";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/exportresearch [format] - Export all Thaumcraft research. Format: json (default), csv, sqlite";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2; // Requires OP or cheat mode in single player
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        final String format;
        if (args.length > 0) {
            format = args[0].toLowerCase();
        } else {
            format = "json";
        }

        if (!format.equals("json") && !format.equals("csv") && !format.equals("sqlite")) {
            sender.addChatMessage(
                new ChatComponentText(EnumChatFormatting.RED + "Invalid format. Use 'json', 'csv', or 'sqlite'"));
            return;
        }

        sender.addChatMessage(
            new ChatComponentText(EnumChatFormatting.YELLOW + "[ThaumicJade] Starting research export..."));

        try {
            // Collect data in a separate thread to avoid freezing
            Thread exportThread = new Thread(() -> {
                try {
                    File outputFile = exportResearch(format);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.GREEN + "[ThaumicJade] Export completed! File saved to: "
                                + outputFile.getAbsolutePath()));
                } catch (Exception e) {
                    ThaumicJade.LOG.error("Failed to export research", e);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
                }
            });
            exportThread.setName("ThaumicJade-ResearchExport");
            exportThread.start();

        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to start export thread", e);
            sender.addChatMessage(
                new ChatComponentText(EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
        }
    }

    /**
     * Export all research to a file.
     */
    private File exportResearch(String format) throws IOException {
        ThaumicJade.LOG.info("Beginning research export in format: " + format);

        // Generate timestamp for this export
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());

        // Get export directory
        File exportDir = new File(Config.aspectExportPath);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        // Collect all research
        List<ResearchData> researchDataList = collectAllResearch();

        ThaumicJade.LOG.info("Collected " + researchDataList.size() + " research entries");

        // Generate filename
        String extension = format.equals("sqlite") ? "db" : format;
        String filename = "thaumcraft_research_" + timestamp + "." + extension;

        File outputFile = new File(exportDir, filename);

        // Write to file based on format
        if (format.equals("json")) {
            writeJsonFormat(outputFile, researchDataList);
        } else if (format.equals("csv")) {
            writeCsvFormat(outputFile, researchDataList);
        } else if (format.equals("sqlite")) {
            writeSqliteFormat(outputFile, researchDataList, timestamp);
        }

        ThaumicJade.LOG.info("Export completed. File written to: " + outputFile.getAbsolutePath());
        return outputFile;
    }

    /**
     * Collect all research from all categories.
     */
    private List<ResearchData> collectAllResearch() {
        List<ResearchData> results = new ArrayList<>();

        // Get all research categories
        Map<String, ResearchCategoryList> categories = ResearchCategories.researchCategories;

        for (Map.Entry<String, ResearchCategoryList> categoryEntry : categories.entrySet()) {
            String categoryKey = categoryEntry.getKey();
            ResearchCategoryList categoryList = categoryEntry.getValue();

            ThaumicJade.LOG.info("Processing category: " + categoryKey);

            // Get all research items in this category
            Map<String, ResearchItem> researchMap = categoryList.research;

            for (Map.Entry<String, ResearchItem> researchEntry : researchMap.entrySet()) {
                try {
                    ResearchItem research = researchEntry.getValue();
                    if (research == null) continue;

                    ResearchData data = new ResearchData();

                    // Basic info
                    data.key = research.key;
                    data.category = research.category;
                    data.name = research.getName();
                    data.displayColumn = research.displayColumn;
                    data.displayRow = research.displayRow;

                    // Research type and flags
                    data.isSpecial = research.isSpecial();
                    data.isRound = research.isRound();
                    data.isStub = research.isStub();
                    data.isSecondary = research.isSecondary();
                    data.isVirtual = research.isVirtual();
                    data.isHidden = research.isHidden();
                    data.isConcealed = research.isConcealed();
                    data.isAutoUnlock = research.isAutoUnlock();

                    // Icon information
                    if (research.icon_item != null) {
                        data.iconItem = getItemStackString(research.icon_item);
                    }
                    if (research.icon_resource != null) {
                        data.iconResource = research.icon_resource.toString();
                    }

                    // Parents (dependencies)
                    if (research.parents != null && research.parents.length > 0) {
                        data.parents = new ArrayList<>();
                        for (String parent : research.parents) {
                            data.parents.add(parent);
                        }
                    }

                    // ParentsHidden (hidden dependencies)
                    if (research.parentsHidden != null && research.parentsHidden.length > 0) {
                        data.parentsHidden = new ArrayList<>();
                        for (String parentHidden : research.parentsHidden) {
                            data.parentsHidden.add(parentHidden);
                        }
                    }

                    // Siblings (alternative research)
                    if (research.siblings != null && research.siblings.length > 0) {
                        data.siblings = new ArrayList<>();
                        for (String sibling : research.siblings) {
                            data.siblings.add(sibling);
                        }
                    }

                    // Tags (required research tags) - these are AspectLists for the minigame
                    // CRITICAL: Preserve aspect order - this determines goal hexagon positions!
                    if (research.tags != null && research.tags.size() > 0) {
                        data.tags = new HashMap<>();
                        data.aspectRequirements = new ArrayList<>();
                        for (Aspect aspect : research.tags.getAspects()) {
                            int amount = research.tags.getAmount(aspect);
                            data.tags.put(aspect.getTag(), amount);
                            // Add to ordered list - index matches ring position
                            data.aspectRequirements.add(new AspectRequirement(aspect.getTag(), amount));
                        }
                    }

                    // Complexity and grid metadata
                    // The research minigame grid is procedurally generated based on complexity
                    data.complexity = research.getComplexity();
                    data.gridRadius = 1 + Math.min(3, data.complexity);
                    data.gridTotalHexagons = calculateHexCount(data.gridRadius);
                    data.gridGoalHexagons = research.tags != null ? research.tags.size() : 0;
                    data.gridBlockedHexagons = data.complexity > 1 ? data.complexity * 2 : 0;

                    // Research pages
                    if (research.getPages() != null && research.getPages().length > 0) {
                        data.pages = new ArrayList<>();
                        for (int i = 0; i < research.getPages().length; i++) {
                            ResearchPage page = research.getPages()[i];
                            PageData pageData = extractPageData(page, i);
                            if (pageData != null) {
                                data.pages.add(pageData);
                            }
                        }
                    }

                    results.add(data);
                    ThaumicJade.LOG.debug("Added research: " + data.key + " (" + data.name + ")");

                } catch (Exception e) {
                    ThaumicJade.LOG.warn("Failed to process research: " + researchEntry.getKey(), e);
                }
            }
        }

        return results;
    }

    /**
     * Extract data from a research page.
     */
    private PageData extractPageData(ResearchPage page, int pageNumber) {
        if (page == null) return null;

        PageData data = new PageData();
        data.pageNumber = pageNumber;
        data.type = page.type.name();

        // Text pages
        if (page.text != null && !page.text.isEmpty()) {
            data.text = page.text;
        }

        // Image pages
        if (page.image != null) {
            data.image = page.image.toString();
        }

        // Recipe pages (various types)
        if (page.recipe != null) {
            data.recipe = extractRecipeData(page.recipe);
        }

        // Crafting recipes
        if (page.recipeOutput != null) {
            data.recipeOutput = getItemStackString(page.recipeOutput);
        }

        return data;
    }

    /**
     * Extract recipe data from various recipe types.
     */
    private RecipeData extractRecipeData(Object recipe) {
        RecipeData data = new RecipeData();

        try {
            if (recipe instanceof IArcaneRecipe) {
                IArcaneRecipe arcaneRecipe = (IArcaneRecipe) recipe;
                data.type = "arcane";
                data.recipeOutput = getItemStackString(arcaneRecipe.getRecipeOutput());

                // Get vis cost
                if (arcaneRecipe.getRecipeOutput() != null) {
                    // Note: Vis cost is stored in the recipe but access varies by version
                    data.aspects = new HashMap<>();
                }

            } else if (recipe instanceof CrucibleRecipe) {
                CrucibleRecipe crucibleRecipe = (CrucibleRecipe) recipe;
                data.type = "crucible";
                data.recipeOutput = getItemStackString(crucibleRecipe.getRecipeOutput());

                // Catalyst
                if (crucibleRecipe.catalyst != null) {
                    data.catalyst = crucibleRecipe.catalyst.toString();
                }

                // Aspects required
                if (crucibleRecipe.aspects != null) {
                    data.aspects = new HashMap<>();
                    for (Aspect aspect : crucibleRecipe.aspects.getAspects()) {
                        data.aspects.put(aspect.getTag(), crucibleRecipe.aspects.getAmount(aspect));
                    }
                }

            } else if (recipe instanceof InfusionRecipe) {
                InfusionRecipe infusionRecipe = (InfusionRecipe) recipe;
                data.type = "infusion";

                // Output (can be ItemStack or String for enchantments)
                if (infusionRecipe.getRecipeOutput() instanceof ItemStack) {
                    data.recipeOutput = getItemStackString((ItemStack) infusionRecipe.getRecipeOutput());
                } else if (infusionRecipe.getRecipeOutput() instanceof String) {
                    data.recipeOutput = (String) infusionRecipe.getRecipeOutput();
                }

                // Input items
                if (infusionRecipe.getComponents() != null && infusionRecipe.getComponents().length > 0) {
                    data.ingredients = new ArrayList<>();
                    for (Object component : infusionRecipe.getComponents()) {
                        if (component != null) {
                            data.ingredients.add(component.toString());
                        }
                    }
                }

                // Central item
                if (infusionRecipe.getRecipeInput() != null) {
                    data.centralItem = infusionRecipe.getRecipeInput()
                        .toString();
                }

                // Aspects required
                if (infusionRecipe.getAspects() != null) {
                    data.aspects = new HashMap<>();
                    for (Aspect aspect : infusionRecipe.getAspects()
                        .getAspects()) {
                        data.aspects.put(
                            aspect.getTag(),
                            infusionRecipe.getAspects()
                                .getAmount(aspect));
                    }
                }

                // Instability
                data.instability = infusionRecipe.getInstability();

            } else {
                // Generic recipe
                data.type = "other";
                data.recipeOutput = recipe.toString();
            }

        } catch (Exception e) {
            ThaumicJade.LOG.warn("Failed to extract recipe data", e);
            data.type = "unknown";
            data.recipeOutput = recipe != null ? recipe.toString() : "null";
        }

        return data;
    }

    /**
     * Convert ItemStack to string representation.
     */
    private String getItemStackString(ItemStack stack) {
        if (stack == null) return null;
        String registryName = net.minecraft.item.Item.itemRegistry.getNameForObject(stack.getItem());
        return registryName + "@" + stack.getItemDamage() + "*" + stack.stackSize;
    }

    /**
     * Write data in JSON format.
     */
    private void writeJsonFormat(File file, List<ResearchData> data) throws IOException {
        FileWriter writer = new FileWriter(file);

        writer.write("{\n");
        writer.write("  \"exportDate\": \"" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\",\n");
        writer.write("  \"totalResearch\": " + data.size() + ",\n");
        writer.write("  \"research\": [\n");

        for (int i = 0; i < data.size(); i++) {
            ResearchData research = data.get(i);
            writer.write("    {\n");
            writer.write("      \"key\": \"" + escapeJson(research.key) + "\",\n");
            writer.write("      \"category\": \"" + escapeJson(research.category) + "\",\n");
            writer.write("      \"name\": \"" + escapeJson(research.name) + "\",\n");
            writer.write("      \"displayColumn\": " + research.displayColumn + ",\n");
            writer.write("      \"displayRow\": " + research.displayRow + ",\n");
            writer.write("      \"isSpecial\": " + research.isSpecial + ",\n");
            writer.write("      \"isRound\": " + research.isRound + ",\n");
            writer.write("      \"isStub\": " + research.isStub + ",\n");
            writer.write("      \"isSecondary\": " + research.isSecondary + ",\n");
            writer.write("      \"isVirtual\": " + research.isVirtual + ",\n");
            writer.write("      \"isHidden\": " + research.isHidden + ",\n");
            writer.write("      \"isConcealed\": " + research.isConcealed + ",\n");
            writer.write("      \"isAutoUnlock\": " + research.isAutoUnlock);

            // Icon
            if (research.iconItem != null) {
                writer.write(",\n      \"iconItem\": \"" + escapeJson(research.iconItem) + "\"");
            }
            if (research.iconResource != null) {
                writer.write(",\n      \"iconResource\": \"" + escapeJson(research.iconResource) + "\"");
            }

            // Dependencies
            if (research.parents != null && !research.parents.isEmpty()) {
                writer.write(",\n      \"parents\": " + listToJson(research.parents));
            }
            if (research.parentsHidden != null && !research.parentsHidden.isEmpty()) {
                writer.write(",\n      \"parentsHidden\": " + listToJson(research.parentsHidden));
            }
            if (research.siblings != null && !research.siblings.isEmpty()) {
                writer.write(",\n      \"siblings\": " + listToJson(research.siblings));
            }

            // Aspect requirements (minigame) - order matters for goal placement!
            if (research.aspectRequirements != null && !research.aspectRequirements.isEmpty()) {
                writer.write(",\n      \"aspectRequirements\": [");
                for (int idx = 0; idx < research.aspectRequirements.size(); idx++) {
                    AspectRequirement req = research.aspectRequirements.get(idx);
                    writer.write("\n        {\"aspect\": \"" + req.aspect + "\", \"amount\": " + req.amount + "}");
                    if (idx < research.aspectRequirements.size() - 1) {
                        writer.write(",");
                    }
                }
                writer.write("\n      ]");
            }

            // Research complexity and grid metadata
            writer.write(",\n      \"complexity\": " + research.complexity);
            writer.write(",\n      \"gridRadius\": " + research.gridRadius);
            writer.write(",\n      \"gridTotalHexagons\": " + research.gridTotalHexagons);
            writer.write(",\n      \"gridGoalHexagons\": " + research.gridGoalHexagons);
            writer.write(",\n      \"gridBlockedHexagons\": " + research.gridBlockedHexagons);

            // Pages
            if (research.pages != null && !research.pages.isEmpty()) {
                writer.write(",\n      \"pages\": [\n");
                for (int j = 0; j < research.pages.size(); j++) {
                    PageData page = research.pages.get(j);
                    writer.write("        " + pageToJson(page));
                    if (j < research.pages.size() - 1) {
                        writer.write(",");
                    }
                    writer.write("\n");
                }
                writer.write("      ]");
            }

            writer.write("\n    }");
            if (i < data.size() - 1) {
                writer.write(",");
            }
            writer.write("\n");
        }

        writer.write("  ]\n");
        writer.write("}\n");
        writer.close();
    }

    /**
     * Convert page data to JSON string.
     */
    private String pageToJson(PageData page) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"pageNumber\": ")
            .append(page.pageNumber);
        sb.append(", \"type\": \"")
            .append(escapeJson(page.type))
            .append("\"");

        if (page.text != null) {
            sb.append(", \"text\": \"")
                .append(escapeJson(page.text))
                .append("\"");
        }
        if (page.image != null) {
            sb.append(", \"image\": \"")
                .append(escapeJson(page.image))
                .append("\"");
        }
        if (page.recipeOutput != null) {
            sb.append(", \"recipeOutput\": \"")
                .append(escapeJson(page.recipeOutput))
                .append("\"");
        }
        if (page.recipe != null) {
            sb.append(", \"recipe\": ")
                .append(recipeToJson(page.recipe));
        }

        sb.append("}");
        return sb.toString();
    }

    /**
     * Convert recipe data to JSON string.
     */
    private String recipeToJson(RecipeData recipe) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"type\": \"")
            .append(escapeJson(recipe.type))
            .append("\"");

        if (recipe.recipeOutput != null) {
            sb.append(", \"output\": \"")
                .append(escapeJson(recipe.recipeOutput))
                .append("\"");
        }
        if (recipe.catalyst != null) {
            sb.append(", \"catalyst\": \"")
                .append(escapeJson(recipe.catalyst))
                .append("\"");
        }
        if (recipe.centralItem != null) {
            sb.append(", \"centralItem\": \"")
                .append(escapeJson(recipe.centralItem))
                .append("\"");
        }
        if (recipe.ingredients != null && !recipe.ingredients.isEmpty()) {
            sb.append(", \"ingredients\": ")
                .append(listToJson(recipe.ingredients));
        }
        if (recipe.aspects != null && !recipe.aspects.isEmpty()) {
            sb.append(", \"aspects\": ")
                .append(mapToJson(recipe.aspects));
        }
        if (recipe.instability > 0) {
            sb.append(", \"instability\": ")
                .append(recipe.instability);
        }

        sb.append("}");
        return sb.toString();
    }

    /**
     * Convert list to JSON array string.
     */
    private String listToJson(List<String> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append("\"")
                .append(escapeJson(list.get(i)))
                .append("\"");
            if (i < list.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Convert map to JSON object string.
     */
    private String mapToJson(Map<String, Integer> map) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        int count = 0;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (count > 0) sb.append(", ");
            sb.append("\"")
                .append(escapeJson(entry.getKey()))
                .append("\": ")
                .append(entry.getValue());
            count++;
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * Write data in CSV format.
     */
    private void writeCsvFormat(File file, List<ResearchData> data) throws IOException {
        FileWriter writer = new FileWriter(file);

        // Write header
        writer.write(
            "Key,Category,Name,DisplayColumn,DisplayRow,IsSpecial,IsRound,IsStub,IsSecondary,IsVirtual,IsHidden,"
                + "IsConcealed,IsAutoUnlock,IconItem,IconResource,Parents,ParentsHidden,Siblings,AspectRequirements,"
                + "Complexity,GridRadius,GridTotalHexagons,GridGoalHexagons,GridBlockedHexagons,PageCount\n");

        // Write data rows
        for (ResearchData research : data) {
            writer.write(escapeCsv(research.key) + ",");
            writer.write(escapeCsv(research.category) + ",");
            writer.write(escapeCsv(research.name) + ",");
            writer.write(research.displayColumn + ",");
            writer.write(research.displayRow + ",");
            writer.write(research.isSpecial + ",");
            writer.write(research.isRound + ",");
            writer.write(research.isStub + ",");
            writer.write(research.isSecondary + ",");
            writer.write(research.isVirtual + ",");
            writer.write(research.isHidden + ",");
            writer.write(research.isConcealed + ",");
            writer.write(research.isAutoUnlock + ",");
            writer.write(escapeCsv(research.iconItem) + ",");
            writer.write(escapeCsv(research.iconResource) + ",");
            writer.write(escapeCsv(research.parents != null ? String.join(";", research.parents) : "") + ",");
            writer
                .write(escapeCsv(research.parentsHidden != null ? String.join(";", research.parentsHidden) : "") + ",");
            writer.write(escapeCsv(research.siblings != null ? String.join(";", research.siblings) : "") + ",");
            // Format aspectRequirements as ordered semicolon-separated list
            String aspectReqStr = "";
            if (research.aspectRequirements != null && !research.aspectRequirements.isEmpty()) {
                List<String> reqStrings = new ArrayList<>();
                for (AspectRequirement req : research.aspectRequirements) {
                    reqStrings.add(req.aspect + ":" + req.amount);
                }
                aspectReqStr = String.join(";", reqStrings);
            }
            writer.write(escapeCsv(aspectReqStr) + ",");
            writer.write(research.complexity + ",");
            writer.write(research.gridRadius + ",");
            writer.write(research.gridTotalHexagons + ",");
            writer.write(research.gridGoalHexagons + ",");
            writer.write(research.gridBlockedHexagons + ",");
            writer.write((research.pages != null ? research.pages.size() : 0) + "\n");
        }

        writer.close();
    }

    /**
     * Write data in SQLite format.
     */
    private void writeSqliteFormat(File file, List<ResearchData> data, String timestamp) throws IOException {
        Connection conn = null;
        try {
            ThaumicJade.LOG.info("Creating SQLite database at: " + file.getAbsolutePath());

            // Register SQLite driver
            try {
                String driverClass = "com.xXseesXx.thaumicjade.shadow.org.sqlite.JDBC";
                Class.forName(driverClass);
                ThaumicJade.LOG.info("Successfully loaded relocated SQLite driver");
            } catch (ClassNotFoundException e) {
                try {
                    Class.forName("org.sqlite.JDBC");
                    ThaumicJade.LOG.info("Successfully loaded original SQLite driver");
                } catch (ClassNotFoundException e2) {
                    throw new IOException("SQLite JDBC driver not found", e2);
                }
            }

            String url = "jdbc:sqlite:" + file.getAbsolutePath();
            conn = DriverManager.getConnection(url);
            conn.setAutoCommit(false);

            // Create tables
            createSqliteTables(conn);

            // Insert metadata
            insertMetadata(conn, timestamp, data.size());

            // Insert research data
            insertResearch(conn, data);

            // Commit transaction
            conn.commit();
            ThaumicJade.LOG.info("SQLite database created successfully with " + data.size() + " research entries");

        } catch (SQLException e) {
            ThaumicJade.LOG.error("SQL error during export", e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ThaumicJade.LOG.error("Failed to rollback transaction", ex);
                }
            }
            throw new IOException("Failed to write SQLite database: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    ThaumicJade.LOG.error("Failed to close database connection", e);
                }
            }
        }
    }

    /**
     * Create SQLite database schema.
     */
    private void createSqliteTables(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();

        // Metadata table
        stmt.execute("CREATE TABLE metadata (key TEXT PRIMARY KEY, value TEXT NOT NULL)");

        // Research table
        stmt.execute(
            "CREATE TABLE research (" + "key TEXT PRIMARY KEY, "
                + "category TEXT NOT NULL, "
                + "name TEXT NOT NULL, "
                + "display_column INTEGER, "
                + "display_row INTEGER, "
                + "is_special BOOLEAN, "
                + "is_round BOOLEAN, "
                + "is_stub BOOLEAN, "
                + "is_secondary BOOLEAN, "
                + "is_virtual BOOLEAN, "
                + "is_hidden BOOLEAN, "
                + "is_concealed BOOLEAN, "
                + "is_auto_unlock BOOLEAN, "
                + "icon_item TEXT, "
                + "icon_resource TEXT, "
                + "complexity INTEGER, "
                + "grid_radius INTEGER, "
                + "grid_total_hexagons INTEGER, "
                + "grid_goal_hexagons INTEGER, "
                + "grid_blocked_hexagons INTEGER"
                + ")");

        // Dependencies table
        stmt.execute(
            "CREATE TABLE dependencies (" + "research_key TEXT NOT NULL, "
                + "dependency_type TEXT NOT NULL, "
                + "dependency_key TEXT NOT NULL, "
                + "FOREIGN KEY(research_key) REFERENCES research(key)"
                + ")");

        // Aspect requirements table
        stmt.execute(
            "CREATE TABLE aspect_requirements (" + "research_key TEXT NOT NULL, "
                + "aspect TEXT NOT NULL, "
                + "amount INTEGER NOT NULL, "
                + "position INTEGER NOT NULL, "
                + "FOREIGN KEY(research_key) REFERENCES research(key)"
                + ")");

        // Pages table
        stmt.execute(
            "CREATE TABLE pages (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "research_key TEXT NOT NULL, "
                + "page_number INTEGER NOT NULL, "
                + "page_type TEXT NOT NULL, "
                + "text TEXT, "
                + "image TEXT, "
                + "recipe_output TEXT, "
                + "recipe_type TEXT, "
                + "FOREIGN KEY(research_key) REFERENCES research(key)"
                + ")");

        // Indexes
        stmt.execute("CREATE INDEX idx_research_category ON research(category)");
        stmt.execute("CREATE INDEX idx_dependencies_research ON dependencies(research_key)");
        stmt.execute("CREATE INDEX idx_aspects_research ON aspect_requirements(research_key)");
        stmt.execute("CREATE INDEX idx_pages_research ON pages(research_key)");

        stmt.close();
    }

    /**
     * Insert metadata.
     */
    private void insertMetadata(Connection conn, String timestamp, int researchCount) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement("INSERT INTO metadata (key, value) VALUES (?, ?)");

        stmt.setString(1, "export_date");
        stmt.setString(2, timestamp.replace("_", " "));
        stmt.executeUpdate();

        stmt.setString(1, "total_research");
        stmt.setString(2, String.valueOf(researchCount));
        stmt.executeUpdate();

        stmt.setString(1, "minecraft_version");
        stmt.setString(2, "1.7.10");
        stmt.executeUpdate();

        stmt.setString(1, "thaumicjade_version");
        stmt.setString(2, Tags.VERSION);
        stmt.executeUpdate();

        stmt.close();
    }

    /**
     * Insert research data.
     */
    private void insertResearch(Connection conn, List<ResearchData> data) throws SQLException {
        PreparedStatement researchStmt = conn.prepareStatement(
            "INSERT INTO research (key, category, name, display_column, display_row, is_special, is_round, "
                + "is_stub, is_secondary, is_virtual, is_hidden, is_concealed, is_auto_unlock, icon_item, icon_resource, "
                + "complexity, grid_radius, grid_total_hexagons, grid_goal_hexagons, grid_blocked_hexagons) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");

        PreparedStatement depStmt = conn.prepareStatement(
            "INSERT INTO dependencies (research_key, dependency_type, dependency_key) VALUES (?, ?, ?)");

        PreparedStatement aspectStmt = conn.prepareStatement(
            "INSERT INTO aspect_requirements (research_key, aspect, amount, position) VALUES (?, ?, ?, ?)");

        PreparedStatement pageStmt = conn.prepareStatement(
            "INSERT INTO pages (research_key, page_number, page_type, text, image, recipe_output, recipe_type) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)");

        for (ResearchData research : data) {
            // Insert main research data
            researchStmt.setString(1, research.key);
            researchStmt.setString(2, research.category);
            researchStmt.setString(3, research.name);
            researchStmt.setInt(4, research.displayColumn);
            researchStmt.setInt(5, research.displayRow);
            researchStmt.setBoolean(6, research.isSpecial);
            researchStmt.setBoolean(7, research.isRound);
            researchStmt.setBoolean(8, research.isStub);
            researchStmt.setBoolean(9, research.isSecondary);
            researchStmt.setBoolean(10, research.isVirtual);
            researchStmt.setBoolean(11, research.isHidden);
            researchStmt.setBoolean(12, research.isConcealed);
            researchStmt.setBoolean(13, research.isAutoUnlock);
            researchStmt.setString(14, research.iconItem);
            researchStmt.setString(15, research.iconResource);
            researchStmt.setInt(16, research.complexity);
            researchStmt.setInt(17, research.gridRadius);
            researchStmt.setInt(18, research.gridTotalHexagons);
            researchStmt.setInt(19, research.gridGoalHexagons);
            researchStmt.setInt(20, research.gridBlockedHexagons);
            researchStmt.executeUpdate();

            // Insert dependencies
            if (research.parents != null) {
                for (String parent : research.parents) {
                    depStmt.setString(1, research.key);
                    depStmt.setString(2, "parent");
                    depStmt.setString(3, parent);
                    depStmt.addBatch();
                }
            }
            if (research.parentsHidden != null) {
                for (String parentHidden : research.parentsHidden) {
                    depStmt.setString(1, research.key);
                    depStmt.setString(2, "parent_hidden");
                    depStmt.setString(3, parentHidden);
                    depStmt.addBatch();
                }
            }
            if (research.siblings != null) {
                for (String sibling : research.siblings) {
                    depStmt.setString(1, research.key);
                    depStmt.setString(2, "sibling");
                    depStmt.setString(3, sibling);
                    depStmt.addBatch();
                }
            }

            // Insert aspect requirements (order preserved for goal placement)
            if (research.aspectRequirements != null) {
                for (int i = 0; i < research.aspectRequirements.size(); i++) {
                    AspectRequirement req = research.aspectRequirements.get(i);
                    aspectStmt.setString(1, research.key);
                    aspectStmt.setString(2, req.aspect);
                    aspectStmt.setInt(3, req.amount);
                    aspectStmt.setInt(4, i); // Position index
                    aspectStmt.addBatch();
                }
            }

            // Insert pages
            if (research.pages != null) {
                for (PageData page : research.pages) {
                    pageStmt.setString(1, research.key);
                    pageStmt.setInt(2, page.pageNumber);
                    pageStmt.setString(3, page.type);
                    pageStmt.setString(4, page.text);
                    pageStmt.setString(5, page.image);
                    pageStmt.setString(6, page.recipeOutput);
                    pageStmt.setString(7, page.recipe != null ? page.recipe.type : null);
                    pageStmt.addBatch();
                }
            }
        }

        depStmt.executeBatch();
        aspectStmt.executeBatch();
        pageStmt.executeBatch();

        researchStmt.close();
        depStmt.close();
        aspectStmt.close();
        pageStmt.close();

        ThaumicJade.LOG.info("Successfully inserted " + data.size() + " research entries");
    }

    /**
     * Escape JSON strings.
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    /**
     * Escape CSV strings.
     */
    private String escapeCsv(String str) {
        if (str == null) return "";
        if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
            return "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }

    /**
     * Calculate the total number of hexagons in a hex grid of given radius.
     * Formula: 1 (center) + sum of 6*r for each ring r from 1 to radius
     * = 1 + 6*(1 + 2 + ... + radius) = 1 + 3*radius*(radius+1)
     */
    private static int calculateHexCount(int radius) {
        return 1 + 3 * radius * (radius + 1);
    }

    /**
     * Aspect requirement with preserved order for goal placement.
     */
    private static class AspectRequirement {

        String aspect;
        int amount;

        AspectRequirement(String aspect, int amount) {
            this.aspect = aspect;
            this.amount = amount;
        }
    }

    /**
     * Research data container.
     */
    private static class ResearchData {

        String key;
        String category;
        String name;
        int displayColumn;
        int displayRow;
        boolean isSpecial;
        boolean isRound;
        boolean isStub;
        boolean isSecondary;
        boolean isVirtual;
        boolean isHidden;
        boolean isConcealed;
        boolean isAutoUnlock;
        String iconItem;
        String iconResource;
        List<String> parents;
        List<String> parentsHidden;
        List<String> siblings;
        Map<String, Integer> tags;
        List<AspectRequirement> aspectRequirements; // Ordered list to match goal placement
        int complexity; // Research complexity (1-3): determines grid size and difficulty
        int gridRadius; // Hex grid radius: 1 + min(3, complexity)
        int gridTotalHexagons; // Total hexagons in grid
        int gridGoalHexagons; // Number of goal hexagons (= number of unique required aspects)
        int gridBlockedHexagons; // Number of blocked hexagons: complexity > 1 ? complexity * 2 : 0
        List<PageData> pages;
    }

    /**
     * Page data container.
     */
    private static class PageData {

        int pageNumber;
        String type;
        String text;
        String image;
        String recipeOutput;
        RecipeData recipe;
    }

    /**
     * Recipe data container.
     */
    private static class RecipeData {

        String type;
        String recipeOutput;
        String catalyst;
        String centralItem;
        List<String> ingredients;
        Map<String, Integer> aspects;
        int instability;
    }
}
