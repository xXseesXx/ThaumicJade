package com.xXseesXx.thaumicjade;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import thaumcraft.api.aspects.Aspect;

/**
 * Command to export all registered Thaumcraft aspects and their colors to various formats.
 * This includes aspects from Thaumcraft and all addons.
 */
public class AspectRegistryExporter extends CommandBase {

    @Override
    public String getCommandName() {
        return "exportaspectregistry";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/exportaspectregistry [format] - Export all registered aspects with colors. Format: json (default), csv, sqlite";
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
            new ChatComponentText(EnumChatFormatting.YELLOW + "[ThaumicJade] Starting aspect registry export..."));

        try {
            // Collect data in a separate thread to avoid freezing
            Thread exportThread = new Thread(() -> {
                try {
                    File outputFile = exportAspectRegistry(format);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.GREEN + "[ThaumicJade] Export completed! File saved to: "
                                + outputFile.getAbsolutePath()));
                } catch (Exception e) {
                    ThaumicJade.LOG.error("Failed to export aspect registry", e);
                    sender.addChatMessage(
                        new ChatComponentText(
                            EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
                }
            });
            exportThread.setName("ThaumicJade-AspectRegistryExport");
            exportThread.start();

        } catch (Exception e) {
            ThaumicJade.LOG.error("Failed to start export thread", e);
            sender.addChatMessage(
                new ChatComponentText(EnumChatFormatting.RED + "[ThaumicJade] Export failed: " + e.getMessage()));
        }
    }

    /**
     * Export all registered aspects and their colors to a file.
     *
     * @param format Output format (json, csv, or sqlite)
     * @return The created file
     */
    private File exportAspectRegistry(String format) throws IOException {
        ThaumicJade.LOG.info("Beginning aspect registry export in format: " + format);

        // Generate timestamp for this export
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());

        // Get export directory
        File exportDir = new File(Config.aspectExportPath);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        // Create images subdirectory
        File imagesDir = new File(exportDir, "aspect_images");
        if (!imagesDir.exists()) {
            imagesDir.mkdirs();
        }

        // Collect all registered aspects and export their images
        List<AspectData> aspectDataList = collectAllAspects(imagesDir);

        ThaumicJade.LOG.info("Collected " + aspectDataList.size() + " registered aspects");

        // Generate filename
        String extension = format.equals("sqlite") ? "db" : format;
        String filename = "thaumcraft_aspect_registry_" + timestamp + "." + extension;

        File outputFile = new File(exportDir, filename);

        // Write to file based on format
        if (format.equals("json")) {
            writeJsonFormat(outputFile, aspectDataList);
        } else if (format.equals("csv")) {
            writeCsvFormat(outputFile, aspectDataList);
        } else if (format.equals("sqlite")) {
            writeSqliteFormat(outputFile, aspectDataList, timestamp);
        }

        ThaumicJade.LOG.info("Export completed. File written to: " + outputFile.getAbsolutePath());
        return outputFile;
    }

    /**
     * Collect all registered Thaumcraft aspects and their properties.
     * Also exports aspect images to the specified directory.
     */
    private List<AspectData> collectAllAspects(File imagesDir) {
        List<AspectData> results = new ArrayList<>();
        int imagesExported = 0;
        int imagesFailed = 0;

        // Iterate through all registered aspects
        // Aspect.aspects is a HashMap<String, Aspect> containing all registered aspects
        for (Aspect aspect : Aspect.aspects.values()) {
            if (aspect != null) {
                AspectData data = new AspectData();
                data.tag = aspect.getTag();
                data.name = aspect.getName();
                data.color = aspect.getColor();

                // Parse RGB components from color integer
                data.red = (aspect.getColor() >> 16) & 0xFF;
                data.green = (aspect.getColor() >> 8) & 0xFF;
                data.blue = aspect.getColor() & 0xFF;

                // Format as hex color string (e.g., #FF5733)
                data.hexColor = String.format("#%06X", aspect.getColor() & 0xFFFFFF);

                // Get component aspects (primal aspects have no components)
                data.isPrimal = (aspect.getComponents() == null || aspect.getComponents().length == 0);

                if (!data.isPrimal && aspect.getComponents() != null) {
                    data.component1Tag = aspect.getComponents()[0].getTag();
                    data.component1Name = aspect.getComponents()[0].getName();
                    if (aspect.getComponents().length > 1) {
                        data.component2Tag = aspect.getComponents()[1].getTag();
                        data.component2Name = aspect.getComponents()[1].getName();
                    }
                }

                // Get the image/texture path
                ResourceLocation imageLocation = aspect.getImage();
                if (imageLocation != null) {
                    data.imagePath = imageLocation.toString();

                    // Export the image file
                    String imageFilename = aspect.getTag() + ".png";
                    File imageFile = new File(imagesDir, imageFilename);
                    data.exportedImagePath = "aspect_images/" + imageFilename;

                    try {
                        if (exportAspectImage(imageLocation, imageFile)) {
                            imagesExported++;
                            ThaumicJade.LOG.debug("Exported image for aspect: " + aspect.getTag());
                        } else {
                            imagesFailed++;
                            data.exportedImagePath = null;
                        }
                    } catch (Exception e) {
                        ThaumicJade.LOG.warn("Failed to export image for aspect: " + aspect.getTag(), e);
                        imagesFailed++;
                        data.exportedImagePath = null;
                    }
                } else {
                    data.imagePath = null;
                    data.exportedImagePath = null;
                }

                results.add(data);
                ThaumicJade.LOG.debug(
                    "Added aspect: " + data.tag
                        + " ("
                        + data.name
                        + ") - Color: "
                        + data.hexColor
                        + " Primal: "
                        + data.isPrimal);
            }
        }

        ThaumicJade.LOG.info("Image export complete: " + imagesExported + " succeeded, " + imagesFailed + " failed");

        return results;
    }

    /**
     * Export an aspect image from the resource location to a file.
     * Returns true if successful, false otherwise.
     */
    @SideOnly(Side.CLIENT)
    private boolean exportAspectImage(ResourceLocation resourceLocation, File outputFile) {
        try {
            // Get the resource manager from Minecraft client
            Minecraft mc = Minecraft.getMinecraft();
            if (mc == null) {
                ThaumicJade.LOG.warn("Minecraft client not available for image export");
                return false;
            }

            // Get the resource
            IResource resource = mc.getResourceManager()
                .getResource(resourceLocation);
            if (resource == null) {
                ThaumicJade.LOG.warn("Could not find resource: " + resourceLocation);
                return false;
            }

            // Read the image
            InputStream inputStream = resource.getInputStream();
            BufferedImage image = ImageIO.read(inputStream);
            inputStream.close();

            if (image == null) {
                ThaumicJade.LOG.warn("Could not read image from: " + resourceLocation);
                return false;
            }

            // Write the image to file
            ImageIO.write(image, "png", outputFile);
            return true;

        } catch (IOException e) {
            ThaumicJade.LOG.warn("IOException while exporting image: " + resourceLocation, e);
            return false;
        } catch (Exception e) {
            ThaumicJade.LOG.warn("Unexpected error while exporting image: " + resourceLocation, e);
            return false;
        }
    }

    /**
     * Write data in JSON format.
     */
    private void writeJsonFormat(File file, List<AspectData> data) throws IOException {
        FileWriter writer = new FileWriter(file);

        writer.write("{\n");
        writer.write("  \"exportDate\": \"" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\",\n");
        writer.write("  \"totalAspects\": " + data.size() + ",\n");
        writer.write("  \"aspects\": [\n");

        for (int i = 0; i < data.size(); i++) {
            AspectData aspect = data.get(i);
            writer.write("    {\n");
            writer.write("      \"tag\": \"" + escapeJson(aspect.tag) + "\",\n");
            writer.write("      \"name\": \"" + escapeJson(aspect.name) + "\",\n");
            writer.write("      \"color\": " + aspect.color + ",\n");
            writer.write("      \"hexColor\": \"" + escapeJson(aspect.hexColor) + "\",\n");
            writer.write("      \"red\": " + aspect.red + ",\n");
            writer.write("      \"green\": " + aspect.green + ",\n");
            writer.write("      \"blue\": " + aspect.blue + ",\n");
            writer.write("      \"isPrimal\": " + aspect.isPrimal);

            if (!aspect.isPrimal && aspect.component1Tag != null) {
                writer.write(",\n");
                writer.write("      \"components\": {\n");
                writer.write("        \"component1\": {\n");
                writer.write("          \"tag\": \"" + escapeJson(aspect.component1Tag) + "\",\n");
                writer.write("          \"name\": \"" + escapeJson(aspect.component1Name) + "\"\n");
                writer.write("        }");

                if (aspect.component2Tag != null) {
                    writer.write(",\n");
                    writer.write("        \"component2\": {\n");
                    writer.write("          \"tag\": \"" + escapeJson(aspect.component2Tag) + "\",\n");
                    writer.write("          \"name\": \"" + escapeJson(aspect.component2Name) + "\"\n");
                    writer.write("        }");
                }

                writer.write("\n      }");
            }

            if (aspect.imagePath != null) {
                writer.write(",\n");
                writer.write("      \"imagePath\": \"" + escapeJson(aspect.imagePath) + "\"");
            }

            if (aspect.exportedImagePath != null) {
                writer.write(",\n");
                writer.write("      \"exportedImagePath\": \"" + escapeJson(aspect.exportedImagePath) + "\"");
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
     * Write data in CSV format.
     */
    private void writeCsvFormat(File file, List<AspectData> data) throws IOException {
        FileWriter writer = new FileWriter(file);

        // Write header
        writer.write(
            "Tag,Name,Color,HexColor,Red,Green,Blue,IsPrimal,Component1Tag,Component1Name,Component2Tag,Component2Name,ImagePath,ExportedImagePath\n");

        // Write data rows
        for (AspectData aspect : data) {
            writer.write(escapeCsv(aspect.tag) + ",");
            writer.write(escapeCsv(aspect.name) + ",");
            writer.write(aspect.color + ",");
            writer.write(escapeCsv(aspect.hexColor) + ",");
            writer.write(aspect.red + ",");
            writer.write(aspect.green + ",");
            writer.write(aspect.blue + ",");
            writer.write(aspect.isPrimal + ",");
            writer.write(escapeCsv(aspect.component1Tag != null ? aspect.component1Tag : "") + ",");
            writer.write(escapeCsv(aspect.component1Name != null ? aspect.component1Name : "") + ",");
            writer.write(escapeCsv(aspect.component2Tag != null ? aspect.component2Tag : "") + ",");
            writer.write(escapeCsv(aspect.component2Name != null ? aspect.component2Name : "") + ",");
            writer.write(escapeCsv(aspect.imagePath != null ? aspect.imagePath : "") + ",");
            writer.write(escapeCsv(aspect.exportedImagePath != null ? aspect.exportedImagePath : "") + "\n");
        }

        writer.close();
    }

    /**
     * Write data in SQLite format with normalized relational schema.
     */
    private void writeSqliteFormat(File file, List<AspectData> data, String timestamp) throws IOException {
        Connection conn = null;
        try {
            ThaumicJade.LOG.info("Creating SQLite database at: " + file.getAbsolutePath());

            // Explicitly register the relocated SQLite driver
            try {
                String driverClass = "com.xXseesXx.thaumicjade.shadow.org.sqlite.JDBC";
                Class.forName(driverClass);
                ThaumicJade.LOG.info("Successfully loaded relocated SQLite driver: " + driverClass);
            } catch (ClassNotFoundException e) {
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
            conn.setAutoCommit(false);
            ThaumicJade.LOG.info("Database connection established");

            // Create tables
            createSqliteTables(conn);

            // Insert metadata
            insertMetadata(conn, timestamp, data.size());

            // Insert aspects
            insertAspects(conn, data);

            // Commit transaction
            conn.commit();
            ThaumicJade.LOG.info("SQLite database created successfully with " + data.size() + " aspects");

        } catch (SQLException e) {
            ThaumicJade.LOG.error("SQL error during export: " + e.getMessage(), e);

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
     * Create the database schema with tables and indexes.
     */
    private void createSqliteTables(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();

        // Create metadata table
        stmt.execute("CREATE TABLE metadata (" + "key TEXT PRIMARY KEY," + "value TEXT NOT NULL" + ")");

        // Create aspects table
        stmt.execute(
            "CREATE TABLE aspects (" + "tag TEXT PRIMARY KEY,"
                + "name TEXT NOT NULL,"
                + "color INTEGER NOT NULL,"
                + "hex_color TEXT NOT NULL,"
                + "red INTEGER NOT NULL,"
                + "green INTEGER NOT NULL,"
                + "blue INTEGER NOT NULL,"
                + "is_primal BOOLEAN NOT NULL,"
                + "component1_tag TEXT,"
                + "component1_name TEXT,"
                + "component2_tag TEXT,"
                + "component2_name TEXT,"
                + "image_path TEXT,"
                + "exported_image_path TEXT"
                + ")");

        // Create indexes for efficient queries
        stmt.execute("CREATE INDEX idx_aspects_name ON aspects(name)");
        stmt.execute("CREATE INDEX idx_aspects_is_primal ON aspects(is_primal)");
        stmt.execute("CREATE INDEX idx_aspects_color ON aspects(hex_color)");
        stmt.execute("CREATE INDEX idx_aspects_component1 ON aspects(component1_tag)");
        stmt.execute("CREATE INDEX idx_aspects_component2 ON aspects(component2_tag)");

        // Create view for primal aspects
        stmt.execute(
            "CREATE VIEW primal_aspects AS " + "SELECT tag, name, color, hex_color, red, green, blue "
                + "FROM aspects "
                + "WHERE is_primal = 1");

        // Create view for compound aspects
        stmt.execute(
            "CREATE VIEW compound_aspects AS " + "SELECT tag, name, color, hex_color, red, green, blue, "
                + "component1_tag, component1_name, component2_tag, component2_name "
                + "FROM aspects "
                + "WHERE is_primal = 0");

        stmt.close();
        ThaumicJade.LOG.info("SQLite schema created successfully");
    }

    /**
     * Insert metadata about the export.
     */
    private void insertMetadata(Connection conn, String timestamp, int aspectCount) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement("INSERT INTO metadata (key, value) VALUES (?, ?)");

        stmt.setString(1, "export_date");
        stmt.setString(2, timestamp.replace("_", " "));
        stmt.executeUpdate();

        stmt.setString(1, "total_aspects");
        stmt.setString(2, String.valueOf(aspectCount));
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
     * Insert all aspects into the database.
     */
    private void insertAspects(Connection conn, List<AspectData> data) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(
            "INSERT INTO aspects (tag, name, color, hex_color, red, green, blue, is_primal, "
                + "component1_tag, component1_name, component2_tag, component2_name, image_path, exported_image_path) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");

        for (AspectData aspect : data) {
            stmt.setString(1, aspect.tag);
            stmt.setString(2, aspect.name);
            stmt.setInt(3, aspect.color);
            stmt.setString(4, aspect.hexColor);
            stmt.setInt(5, aspect.red);
            stmt.setInt(6, aspect.green);
            stmt.setInt(7, aspect.blue);
            stmt.setBoolean(8, aspect.isPrimal);
            stmt.setString(9, aspect.component1Tag);
            stmt.setString(10, aspect.component1Name);
            stmt.setString(11, aspect.component2Tag);
            stmt.setString(12, aspect.component2Name);
            stmt.setString(13, aspect.imagePath);
            stmt.setString(14, aspect.exportedImagePath);
            stmt.executeUpdate();
        }

        stmt.close();
        ThaumicJade.LOG.info("Successfully inserted " + data.size() + " aspects");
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
     * Data class to hold aspect information.
     */
    private static class AspectData {

        String tag;
        String name;
        int color;
        String hexColor;
        int red;
        int green;
        int blue;
        boolean isPrimal;
        String component1Tag;
        String component1Name;
        String component2Tag;
        String component2Name;
        String imagePath;
        String exportedImagePath; // Relative path to exported image file
    }
}
