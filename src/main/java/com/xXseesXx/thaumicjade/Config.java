package com.xXseesXx.thaumicjade;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public class Config {

    private static Configuration configuration;

    // Existing fields
    public static boolean enableThaumcraftTooltips = true;
    public static String aspectSortMode = "BY_ASPECT_TYPE";
    public static int aspectGridLayout = 6;
    public static String aspectExportPath = "thaumicjade_exports";

    // New field for research solver
    public static boolean legitMode = false;

    public static void init(File configFile) {
        configuration = new Configuration(configFile);
        synchronizeConfiguration(configFile);
    }

    public static void synchronizeConfiguration(File configFile) {
        if (configuration == null) {
            configuration = new Configuration(configFile);
        }

        enableThaumcraftTooltips = configuration.getBoolean(
            "enableThaumcraftTooltips",
            Configuration.CATEGORY_GENERAL,
            true,
            "Enable Thaumcraft aspect tooltips");

        aspectSortMode = configuration.getString(
            "aspectSortMode",
            Configuration.CATEGORY_GENERAL,
            "BY_ASPECT_TYPE",
            "Sort mode for aspects: BY_ASPECT_TYPE, BY_AMOUNT, ALPHABETICAL");

        aspectGridLayout = configuration
            .getInt("aspectGridLayout", Configuration.CATEGORY_GENERAL, 6, 3, 10, "Number of columns in aspect grid");

        aspectExportPath = configuration.getString(
            "aspectExportPath",
            Configuration.CATEGORY_GENERAL,
            "thaumicjade_exports",
            "Path for aspect/research exports");

        legitMode = configuration.getBoolean(
            "legitMode",
            "research_solver",
            false,
            "When enabled, the research solver will only place aspects you actually have in stock. When disabled, it places aspects even if you have 0 (exploits Thaumcraft's lack of server-side validation).");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
