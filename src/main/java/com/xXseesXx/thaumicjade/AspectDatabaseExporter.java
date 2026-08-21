package com.xXseesXx.thaumicjade;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

/**
 * Command to export all items/blocks and their Thaumcraft aspects to a JSON database file.
 * Works with any modpack by dynamically scanning all registered items.
 */
public class AspectDatabaseExporter extends CommandBase {

    @Override
    public String getCommandName() {
        return "exportaspects";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/exportaspects [format] - Export all items and their aspects. Format: json (default), csv, sqlite";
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
            new ChatComponentText(EnumChatFormatting.YELLOW + "[ThaumicJade] Starting aspect database export..."));

        try {
            // Collect data in a separate thread to avoid freezing
            Thread exportThread = new Thread(() -> {
                try {
                    File outputFile = exportAspectDatabase(format);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.GREEN + "[ThaumicJade] Export completed! File saved to: "
                                + outputFile.getAbsolutePath()));
                } catch (Exception e) {
                    ThaumicJade.LOG.error("Failed to export aspect database", e);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
                }
            });
            exportThread.setName("ThaumicJade-AspectExport");
            exportThread.start();

        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to start export thread", e);
            sender.addChatMessage(
                new ChatComponentText(EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
        }
    }

    /**
     * Export all items and their aspects to a database file.
     *
     * @param format Output format (json or csv)
     * @return The created file
     */
    private File exportAspectDatabase(String format) throws IOException {
        ThaumicJade.LOG.info("Beginning aspect database export in format: " + format);

        // Collect all items and their aspects
        List<ItemAspectData> itemDataList = collectAllItemAspects();

        ThaumicJade.LOG.info("Collected aspect data for " + itemDataList.size() + " items");

        // Generate filename with timestamp
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        String extension = format.equals("sqlite") ? "db" : format;
        String filename = "thaumcraft_aspects_" + timestamp + "." + extension;

        // Get export directory
        File exportDir = new File(Config.aspectExportPath);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        File outputFile = new File(exportDir, filename);

        // Write to file based on format
        if (format.equals("json")) {
            writeJsonFormat(outputFile, itemDataList);
        } else if (format.equals("csv")) {
            writeCsvFormat(outputFile, itemDataList);
        } else if (format.equals("sqlite")) {
            writeSqliteFormat(outputFile, itemDataList, timestamp);
        }

        ThaumicJade.LOG.info("Export completed. File written to: " + outputFile.getAbsolutePath());
        return outputFile;
    }

    /**
     * Collect aspects for all registered items and blocks.
     */
    private List<ItemAspectData> collectAllItemAspects() {
        List<ItemAspectData> results = new ArrayList<>();
        int itemsScanned = 0;
        int itemsWithAspects = 0;

        // Iterate through all registered items
        for (Object obj : Item.itemRegistry) {
            try {
                Item item = (Item) obj;
                if (item == null) continue;

                itemsScanned++;

                // Get the registry name for this item
                String registryName = Item.itemRegistry.getNameForObject(item);
                String modId = "unknown";
                String itemName = registryName;

                // Parse modId:itemName format
                if (registryName != null && registryName.contains(":")) {
                    String[] parts = registryName.split(":", 2);
                    modId = parts[0];
                    itemName = parts[1];
                }

                // Try to get aspects for this item with metadata 0
                ItemStack stack = new ItemStack(item, 1, 0);

                // Collect variants to check
                List<ItemStack> variants = new ArrayList<>();
                variants.add(stack);

                // For blocks and items with subtypes, try metadata variants
                if (item.getHasSubtypes() || item instanceof ItemBlock) {
                    // Try common metadata values
                    for (int meta = 1; meta <= 15; meta++) {
                        try {
                            ItemStack metaStack = new ItemStack(item, 1, meta);
                            // Only add if it has a different display name (different subtype)
                            if (metaStack.getDisplayName() != null && !metaStack.getDisplayName()
                                .equals(stack.getDisplayName())) {
                                variants.add(metaStack);
                            }
                        } catch (Exception e) {
                            // Some metadata values might be invalid
                            continue;
                        }
                    }
                }

                // Process each variant
                for (ItemStack variant : variants) {
                    try {
                        AspectList variantAspects = ThaumcraftApiHelper.getObjectAspects(variant);

                        if (variantAspects != null && variantAspects.size() > 0) {
                            ItemAspectData data = new ItemAspectData();
                            data.modId = modId;
                            data.itemName = itemName;
                            data.displayName = variant.getDisplayName();
                            data.metadata = variant.getItemDamage();
                            data.aspects = convertAspectList(variantAspects);

                            results.add(data);
                            itemsWithAspects++;
                        }
                    } catch (Exception e) {
                        // Some items might cause errors when queried
                        continue;
                    }
                }

            } catch (Exception e) {
                // Log but continue - some items might cause issues
                ThaumicJade.LOG.debug("Error processing item", e);
            }
        }

        ThaumicJade.LOG.info("Scanned " + itemsScanned + " items, found " + itemsWithAspects + " with aspects");
        return results;
    }

    /**
     * Convert AspectList to a map for easier serialization.
     */
    private Map<String, Integer> convertAspectList(AspectList aspects) {
        Map<String, Integer> result = new HashMap<>();
        if (aspects != null) {
            for (Aspect aspect : aspects.getAspects()) {
                result.put(aspect.getTag(), aspects.getAmount(aspect));
            }
        }
        return result;
    }

    /**
     * Write data in JSON format.
     */
    private void writeJsonFormat(File file, List<ItemAspectData> data) throws IOException {
        FileWriter writer = new FileWriter(file);

        writer.write("{\n");
        writer.write("  \"exportDate\": \"" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\",\n");
        writer.write("  \"totalItems\": " + data.size() + ",\n");
        writer.write("  \"items\": [\n");

        for (int i = 0; i < data.size(); i++) {
            ItemAspectData item = data.get(i);
            writer.write("    {\n");
            writer.write("      \"modId\": \"" + escapeJson(item.modId) + "\",\n");
            writer.write("      \"itemName\": \"" + escapeJson(item.itemName) + "\",\n");
            writer.write("      \"displayName\": \"" + escapeJson(item.displayName) + "\",\n");
            writer.write("      \"metadata\": " + item.metadata + ",\n");
            writer.write("      \"aspects\": {\n");

            int aspectCount = 0;
            for (Map.Entry<String, Integer> aspect : item.aspects.entrySet()) {
                writer.write("        \"" + escapeJson(aspect.getKey()) + "\": " + aspect.getValue());
                if (aspectCount < item.aspects.size() - 1) {
                    writer.write(",");
                }
                writer.write("\n");
                aspectCount++;
            }

            writer.write("      }\n");
            writer.write("    }");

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
     * Write data in CSV format.
     */
    private void writeCsvFormat(File file, List<ItemAspectData> data) throws IOException {
        FileWriter writer = new FileWriter(file);

        // Write header
        writer.write("ModId,ItemName,DisplayName,Metadata,AspectTag,AspectAmount\n");

        // Write data rows
        for (ItemAspectData item : data) {
            for (Map.Entry<String, Integer> aspect : item.aspects.entrySet()) {
                writer.write(escapeCsv(item.modId) + ",");
                writer.write(escapeCsv(item.itemName) + ",");
                writer.write(escapeCsv(item.displayName) + ",");
                writer.write(item.metadata + ",");
                writer.write(escapeCsv(aspect.getKey()) + ",");
                writer.write(aspect.getValue() + "\n");
            }
        }

        writer.close();
    }

    /**
     * Write data in SQLite format with normalized relational schema.
     * Creates two main tables: items and aspects, plus metadata table.
     */
    private void writeSqliteFormat(File file, List<ItemAspectData> data, String timestamp) throws IOException {
        Connection conn = null;
        try {
            // Create database connection (JDBC will auto-detect the driver)
            ThaumicJade.LOG.info("Creating SQLite database at: " + file.getAbsolutePath());

            // Explicitly register the relocated SQLite driver for Java 9+ module compatibility
            try {
                // Try to load the relocated driver class
                String driverClass = "com.xXseesXx.thaumicjade.shadow.org.sqlite.JDBC";
                Class.forName(driverClass);
                ThaumicJade.LOG.info("Successfully loaded relocated SQLite driver: " + driverClass);
            } catch (ClassNotFoundException e) {
                // Fallback: try original class name (in case shadow is disabled)
                try {
                    Class.forName("org.sqlite.JDBC");
                    ThaumicJade.LOG.info("Successfully loaded original SQLite driver");
                } catch (ClassNotFoundException e2) {
                    ThaumicJade.LOG.error("Could not find SQLite JDBC driver", e2);
                    throw new IOException("SQLite JDBC driver not found in jar", e2);
                }
            }

            String url = "jdbc:sqlite:" + file.getAbsolutePath();
            conn = DriverManager.getConnection(url);
            conn.setAutoCommit(false); // Use transactions for performance
            ThaumicJade.LOG.info("Database connection established");

            // Create tables
            ThaumicJade.LOG.info("Creating database schema...");
            createSqliteTables(conn);
            ThaumicJade.LOG.info("Schema created successfully");

            // Insert metadata
            ThaumicJade.LOG.info("Inserting metadata...");
            insertMetadata(conn, timestamp, data.size());
            ThaumicJade.LOG.info("Metadata inserted");

            // Insert items and aspects
            ThaumicJade.LOG.info("Inserting " + data.size() + " items and their aspects...");
            insertItemsAndAspects(conn, data);
            ThaumicJade.LOG.info("Items and aspects inserted");

            // Commit transaction
            ThaumicJade.LOG.info("Committing transaction...");
            conn.commit();
            ThaumicJade.LOG.info("SQLite database created successfully with " + data.size() + " items");

        } catch (SQLException e) {
            ThaumicJade.LOG.error("SQL error during export: " + e.getMessage(), e);
            ThaumicJade.LOG.error("SQL State: " + e.getSQLState());
            ThaumicJade.LOG.error("Error Code: " + e.getErrorCode());

            if (conn != null) {
                try {
                    conn.rollback();
                    ThaumicJade.LOG.info("Transaction rolled back successfully");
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
     * Create the database schema with tables and indexes.
     */
    private void createSqliteTables(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();

        // Create metadata table
        stmt.execute("CREATE TABLE metadata (" + "key TEXT PRIMARY KEY," + "value TEXT NOT NULL" + ")");

        // Create items table
        stmt.execute(
            "CREATE TABLE items (" + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "mod_id TEXT NOT NULL,"
                + "item_name TEXT NOT NULL,"
                + "display_name TEXT NOT NULL,"
                + "metadata INTEGER NOT NULL"
                + ")");

        // Create aspects table
        stmt.execute(
            "CREATE TABLE aspects (" + "item_id INTEGER NOT NULL,"
                + "aspect TEXT NOT NULL,"
                + "amount INTEGER NOT NULL,"
                + "PRIMARY KEY (item_id, aspect),"
                + "FOREIGN KEY (item_id) REFERENCES items(id)"
                + ")");

        // Create indexes for efficient queries
        stmt.execute("CREATE INDEX idx_items_mod_id ON items(mod_id)");
        stmt.execute("CREATE INDEX idx_items_item_name ON items(item_name)");
        stmt.execute("CREATE INDEX idx_items_display_name ON items(display_name)");
        stmt.execute("CREATE INDEX idx_aspects_aspect ON aspects(aspect)");
        stmt.execute("CREATE INDEX idx_aspects_amount ON aspects(aspect, amount)");

        // Create view for item aspect counts
        stmt.execute(
            "CREATE VIEW item_aspects AS " + "SELECT i.id, i.mod_id, i.item_name, i.display_name, i.metadata, "
                + "COUNT(a.aspect) AS aspect_count "
                + "FROM items i "
                + "LEFT JOIN aspects a ON a.item_id = i.id "
                + "GROUP BY i.id");

        stmt.close();
        ThaumicJade.LOG.info("SQLite schema created successfully");
    }

    /**
     * Insert metadata about the export.
     */
    private void insertMetadata(Connection conn, String timestamp, int itemCount) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement("INSERT INTO metadata (key, value) VALUES (?, ?)");

        // Export date
        stmt.setString(1, "export_date");
        stmt.setString(2, timestamp.replace("_", " "));
        stmt.executeUpdate();

        // Total items
        stmt.setString(1, "total_items");
        stmt.setString(2, String.valueOf(itemCount));
        stmt.executeUpdate();

        // Minecraft version
        stmt.setString(1, "minecraft_version");
        stmt.setString(2, "1.7.10");
        stmt.executeUpdate();

        // Mod version
        stmt.setString(1, "thaumicjade_version");
        stmt.setString(2, Tags.VERSION);
        stmt.executeUpdate();

        stmt.close();
    }

    /**
     * Insert all items and their aspects into the database.
     */
    private void insertItemsAndAspects(Connection conn, List<ItemAspectData> data) throws SQLException {
        PreparedStatement itemStmt = conn.prepareStatement(
            "INSERT INTO items (mod_id, item_name, display_name, metadata) VALUES (?, ?, ?, ?)",
            Statement.RETURN_GENERATED_KEYS);

        PreparedStatement aspectStmt = conn
            .prepareStatement("INSERT INTO aspects (item_id, aspect, amount) VALUES (?, ?, ?)");

        int itemCount = 0;
        int aspectCount = 0;
        int batchCount = 0;

        for (ItemAspectData item : data) {
            try {
                // Insert item
                itemStmt.setString(1, item.modId);
                itemStmt.setString(2, item.itemName);
                itemStmt.setString(3, item.displayName);
                itemStmt.setInt(4, item.metadata);
                itemStmt.executeUpdate();
                itemCount++;

                // Get the generated item ID
                ResultSet rs = itemStmt.getGeneratedKeys();
                if (rs.next()) {
                    long itemId = rs.getLong(1);

                    // Insert aspects for this item
                    for (Map.Entry<String, Integer> aspect : item.aspects.entrySet()) {
                        aspectStmt.setLong(1, itemId);
                        aspectStmt.setString(2, aspect.getKey());
                        aspectStmt.setInt(3, aspect.getValue());
                        aspectStmt.addBatch();
                        aspectCount++;
                    }
                }
                rs.close();

                // Execute batch every 100 items for better performance
                batchCount++;
                if (batchCount >= 100) {
                    aspectStmt.executeBatch();
                    batchCount = 0;

                    // Log progress for large exports
                    if (itemCount % 500 == 0) {
                        ThaumicJade.LOG.info("Inserted " + itemCount + " items so far...");
                    }
                }
            } catch (SQLException e) {
                ThaumicJade.LOG.error(
                    "Failed to insert item: " + item.displayName + " (" + item.modId + ":" + item.itemName + ")",
                    e);
                throw e; // Re-throw to rollback entire transaction
            }
        }

        // Execute remaining batch
        if (batchCount > 0) {
            aspectStmt.executeBatch();
        }

        ThaumicJade.LOG.info("Successfully inserted " + itemCount + " items with " + aspectCount + " total aspects");

        itemStmt.close();
        aspectStmt.close();
    }

    /**
     * Escape special characters for JSON.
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
     * Escape special characters for CSV.
     */
    private String escapeCsv(String str) {
        if (str == null) return "";
        if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
            return "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }

    /**
     * Data class to hold item and aspect information.
     */
    private static class ItemAspectData {

        String modId;
        String itemName;
        String displayName;
        int metadata;
        Map<String, Integer> aspects;
    }
}
