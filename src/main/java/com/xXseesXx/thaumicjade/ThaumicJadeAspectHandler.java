package com.xXseesXx.thaumicjade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import cpw.mods.fml.common.Optional;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

@Optional.Interface(iface = "codechicken.nei.recipe.TemplateRecipeHandler", modid = "NotEnoughItems")
public class ThaumicJadeAspectHandler extends TemplateRecipeHandler {

    private static Map<Aspect, List<ItemStack>> aspectToItemsCache = new HashMap<>();
    private static boolean cacheBuilt = false;

    // Grid Layout Configuration
    private static final int ITEMS_PER_ROW = 3;
    private static final int START_X = 8;
    private static final int ITEM_SPACING_X = 54;
    private static final int ASPECT_OFFSET_Y = -18;

    // Dynamic layout values (will be set based on config)
    private static int ROWS_PER_PAGE = 2;
    private static int START_Y = 14;
    private static int ITEM_SPACING_Y = 42;

    // Sort Mode System
    public enum SortMode {

        BY_ASPECT_TYPE("Aspect Name"),
        BY_AMOUNT("Amount"),
        BY_ITEM_NAME("Item Name"),
        BY_RARITY("Rarity");

        private final String displayName;

        SortMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public SortMode next() {
            SortMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    private static SortMode currentSortMode = SortMode.BY_ASPECT_TYPE;

    // Load configuration and apply layout settings
    private static void applyLayoutConfig() {
        int layout = Config.aspectGridLayout;
        if (layout != 6 && layout != 9) {
            ThaumicJade.LOG.warn("Invalid grid layout '" + layout + "', using default: 6");
            layout = 6;
            Config.aspectGridLayout = 6;
        }

        if (layout == 9) {
            ROWS_PER_PAGE = 3;
            START_Y = 8;
            ITEM_SPACING_Y = 30;
        } else {
            ROWS_PER_PAGE = 2;
            START_Y = 14;
            ITEM_SPACING_Y = 42;
        }
    }

    // Load sort mode from config
    private static void loadSortModeFromConfig() {
        try {
            currentSortMode = SortMode.valueOf(Config.aspectSortMode);
        } catch (IllegalArgumentException e) {
            ThaumicJade.LOG.warn("Invalid sort mode '" + Config.aspectSortMode + "', using default: BY_ASPECT_TYPE");
            currentSortMode = SortMode.BY_ASPECT_TYPE;
            Config.aspectSortMode = currentSortMode.name();
        }
    }

    // Grid position helper class
    private static class GridPosition {

        final int x;
        final int y;

        GridPosition(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    // Calculate grid position for item based on index
    private GridPosition getGridPosition(int index) {
        if (index < 0) {
            index = 0;
        }
        int row = index / ITEMS_PER_ROW;
        int col = index % ITEMS_PER_ROW;
        return new GridPosition(START_X + (col * ITEM_SPACING_X), START_Y + (row * ITEM_SPACING_Y));
    }

    // Calculate grid position for aspect icon (above item)
    private GridPosition getAspectPosition(int index) {
        GridPosition itemPos = getGridPosition(index);
        return new GridPosition(itemPos.x, itemPos.y + ASPECT_OFFSET_Y);
    }

    // Get comparator based on current sort mode
    private static Comparator<ItemAspectPair> getComparator(SortMode mode) {
        switch (mode) {
            case BY_AMOUNT:
                return new Comparator<ItemAspectPair>() {

                    @Override
                    public int compare(ItemAspectPair a, ItemAspectPair b) {
                        // Amount descending
                        int amountCompare = Integer.compare(b.amount, a.amount);
                        if (amountCompare != 0) return amountCompare;
                        // Then aspect name
                        return compareAspectNames(a.aspect, b.aspect);
                    }
                };

            case BY_ITEM_NAME:
                return new Comparator<ItemAspectPair>() {

                    @Override
                    public int compare(ItemAspectPair a, ItemAspectPair b) {
                        // Item display name
                        String nameA = a.item.getDisplayName();
                        String nameB = b.item.getDisplayName();
                        int nameCompare = nameA.compareTo(nameB);
                        if (nameCompare != 0) return nameCompare;
                        // Then aspect name
                        return compareAspectNames(a.aspect, b.aspect);
                    }
                };

            case BY_RARITY:
                return new Comparator<ItemAspectPair>() {

                    @Override
                    public int compare(ItemAspectPair a, ItemAspectPair b) {
                        // Calculate rarity (fewer items = more rare)
                        List<ItemStack> itemsA = aspectToItemsCache.get(a.aspect);
                        List<ItemStack> itemsB = aspectToItemsCache.get(b.aspect);
                        int rarityA = itemsA != null ? itemsA.size() : 0;
                        int rarityB = itemsB != null ? itemsB.size() : 0;
                        int rarityCompare = Integer.compare(rarityA, rarityB);
                        if (rarityCompare != 0) return rarityCompare;
                        // Then aspect name
                        return compareAspectNames(a.aspect, b.aspect);
                    }
                };

            case BY_ASPECT_TYPE:
            default:
                return new Comparator<ItemAspectPair>() {

                    @Override
                    public int compare(ItemAspectPair a, ItemAspectPair b) {
                        // Aspect name ascending
                        int nameCompare = compareAspectNames(a.aspect, b.aspect);
                        if (nameCompare != 0) return nameCompare;
                        // Then amount descending
                        return Integer.compare(b.amount, a.amount);
                    }
                };
        }
    }

    private static int compareAspectNames(Aspect a, Aspect b) {
        String nameA = a.getName();
        String nameB = b.getName();
        if (nameA == null && nameB == null) return 0;
        if (nameA == null) return 1;
        if (nameB == null) return -1;
        return nameA.compareTo(nameB);
    }

    public class CachedAspectRecipe extends CachedRecipe {

        Aspect aspect;
        ItemStack item;
        int aspectAmount;
        String aspectName;
        int gridIndex;

        public CachedAspectRecipe(Aspect aspect, ItemStack itemStack, int amount, int gridIndex) {
            this.aspect = aspect;
            this.aspectName = aspect.getName();
            this.item = itemStack.copy();
            this.item.stackSize = 1;
            this.aspectAmount = amount;
            this.gridIndex = gridIndex;
        }

        @Override
        public PositionedStack getResult() {
            // Use grid position instead of hardcoded center
            GridPosition pos = getGridPosition(gridIndex);
            return new PositionedStack(item, pos.x, pos.y);
        }

        @Override
        public PositionedStack getIngredient() {
            return null;
        }

        @Override
        public List<PositionedStack> getOtherStacks() {
            return new ArrayList<>();
        }
    }

    @Override
    public String getRecipeName() {
        return "Aspect Origins";
    }

    @Override
    public String getGuiTexture() {
        return "nei:textures/gui/recipebg.png";
    }

    @Override
    public String getOverlayIdentifier() {
        return "thaumicjade.aspects";
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new java.awt.Rectangle(0, 0, 166, 100), "thaumicjade.aspects"));
    }

    @Override
    public int recipiesPerPage() {
        return ITEMS_PER_ROW * ROWS_PER_PAGE; // 3x2 = 6 items per page
    }

    @Override
    public TemplateRecipeHandler newInstance() {
        return new ThaumicJadeAspectHandler();
    }

    public String getHandlerName() {
        return "Aspect Origins";
    }

    public String getHandlerModId() {
        return "thaumicjade";
    }

    public boolean hasOverlay() {
        return false; // Hide handler details overlay
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (outputId.equals("thaumicjade.aspects") && Config.enableThaumcraftTooltips) {
            // Load configuration
            applyLayoutConfig();
            loadSortModeFromConfig();

            buildCache();

            // Create a list of all item-aspect combinations sorted by aspect amount
            List<ItemAspectPair> allPairs = new ArrayList<>();

            for (Map.Entry<Aspect, List<ItemStack>> entry : aspectToItemsCache.entrySet()) {
                Aspect aspect = entry.getKey();
                if (aspect == null) continue;

                List<ItemStack> items = entry.getValue();
                if (items == null || items.isEmpty()) continue;

                for (ItemStack stack : items) {
                    int amount = stack.stackSize; // We stored aspect amount in stackSize
                    allPairs.add(new ItemAspectPair(aspect, stack, amount));
                }
            }

            // Sort by aspect name first, then by amount descending
            Collections.sort(allPairs, getComparator(currentSortMode));

            // Create one recipe per item with grid index
            int itemsPerPage = recipiesPerPage();
            for (int i = 0; i < allPairs.size(); i++) {
                ItemAspectPair pair = allPairs.get(i);
                int gridIndex = i % itemsPerPage;
                arecipes.add(new CachedAspectRecipe(pair.aspect, pair.item, pair.amount, gridIndex));
            }
        }
    }

    // Helper class to store item-aspect pairs
    private static class ItemAspectPair {

        Aspect aspect;
        ItemStack item;
        int amount;

        ItemAspectPair(Aspect aspect, ItemStack item, int amount) {
            this.aspect = aspect;
            this.item = item;
            this.amount = amount;
        }
    }

    // Sort button UI
    private static class SortButton {

        static final int X = 145;
        static final int Y = 3;
        static final int WIDTH = 16;
        static final int HEIGHT = 16;

        static boolean isMouseOver(int mouseX, int mouseY) {
            return mouseX >= X && mouseX < X + WIDTH && mouseY >= Y && mouseY < Y + HEIGHT;
        }

        static void draw() {
            GL11.glPushMatrix();
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);

            // Draw background box
            GuiDraw.drawRect(X, Y, X + WIDTH, Y + HEIGHT, 0x80000000);

            // Draw sort indicator text
            String indicator = getSortIndicator();
            int textX = X + (WIDTH - GuiDraw.getStringWidth(indicator)) / 2;
            int textY = Y + (HEIGHT - 8) / 2;
            GuiDraw.drawString(indicator, textX, textY, 0xFFFFFF, false);

            GL11.glPopMatrix();
        }

        static String getSortIndicator() {
            switch (currentSortMode) {
                case BY_AMOUNT:
                    return "#";
                case BY_ITEM_NAME:
                    return "A";
                case BY_ASPECT_TYPE:
                    return "T";
                case BY_RARITY:
                    return "R";
                default:
                    return "?";
            }
        }

        static void onClick() {
            currentSortMode = currentSortMode.next();
            Config.aspectSortMode = currentSortMode.name();
            // Force rebuild of recipe list
            cacheBuilt = false;
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (!Config.enableThaumcraftTooltips) {
            return;
        }

        buildCache();

        // Find which aspects this item has
        AspectList aspects = ThaumcraftApiHelper.getObjectAspects(result);
        if (aspects != null && aspects.size() > 0) {
            int index = 0;
            for (Aspect aspect : aspects.getAspects()) {
                int amount = aspects.getAmount(aspect);
                int gridIndex = index % recipiesPerPage();
                arecipes.add(new CachedAspectRecipe(aspect, result, amount, gridIndex));
                index++;
            }
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        loadCraftingRecipes(ingredient);
    }

    @Override
    public void drawBackground(int recipe) {
        GL11.glColor4f(1, 1, 1, 1);
        GuiDraw.changeTexture(getGuiTexture());
        GuiDraw.drawTexturedModalRect(0, 0, 5, 11, 166, 100);
    }

    @Override
    public void drawForeground(int recipe) {
        super.drawForeground(recipe);

        // Setup GL state once for all aspect icons
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        // Draw sort button
        SortButton.draw();

        // Render all aspect icons for items on current page
        int itemsPerPage = recipiesPerPage();
        for (int i = 0; i < itemsPerPage; i++) {
            int recipeIndex = recipe + i;
            if (recipeIndex < arecipes.size()) {
                CachedRecipe cr = arecipes.get(recipeIndex);
                if (cr instanceof CachedAspectRecipe) {
                    CachedAspectRecipe car = (CachedAspectRecipe) cr;
                    GridPosition aspectPos = getAspectPosition(car.gridIndex);
                    renderAspectIconBatched(car.aspect, aspectPos.x, aspectPos.y, car.aspectAmount);
                }
            }
        }

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    // Optimized batched rendering (GL state already set up by caller)
    @Optional.Method(modid = "Thaumcraft")
    private void renderAspectIconBatched(Aspect aspect, int x, int y, int amount) {
        if (aspect == null) return;

        try {
            // Use Thaumcraft's native aspect rendering (without redundant GL state setup)
            thaumcraft.client.lib.UtilsFX.drawTag(x, y, aspect, amount, 0, 1.0);
        } catch (Exception e) {
            // Fallback to manual rendering
            renderAspectIconFallbackBatched(aspect, x, y, amount);
        }
    }

    private void renderAspectIconFallbackBatched(Aspect aspect, int x, int y, int amount) {
        if (aspect == null) return;

        try {
            // Bind aspect texture and render (assumes GL state already configured)
            net.minecraft.client.renderer.texture.TextureManager texManager = net.minecraft.client.Minecraft
                .getMinecraft()
                .getTextureManager();
            texManager.bindTexture(aspect.getImage());

            // Apply aspect color tint
            int color = aspect.getColor();
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;
            GL11.glColor4f(r, g, b, 1.0f);

            GuiDraw.drawTexturedModalRect(x, y, 0, 0, 16, 16);

            // Reset color
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);

            // Draw amount text overlay
            if (amount > 0) {
                GL11.glPushMatrix();
                GL11.glScalef(0.5f, 0.5f, 1.0f);
                String amountStr = String.valueOf(amount);
                int textX = (x + 16 - amountStr.length() * 3) * 2;
                int textY = (y + 9) * 2;
                GuiDraw.drawString(amountStr, textX, textY, 0xFFFFFF, true);
                GL11.glPopMatrix();
            }
        } catch (Exception e) {
            // Silent fail in batched mode
        }
    }

    @Override
    public List<String> handleTooltip(codechicken.nei.recipe.GuiRecipe<?> gui, List<String> currenttip, int recipe) {
        if (currenttip.isEmpty()) {
            // Get mouse position relative to the GUI
            java.awt.Point mousePos = GuiDraw.getMousePosition();
            int mouseX = mousePos.x;
            int mouseY = mousePos.y;

            // Check if hovering over sort button
            if (SortButton.isMouseOver(mouseX, mouseY)) {
                currenttip.add("\u00A7eCycle Sort Mode");
                currenttip.add("\u00A77Current: " + currentSortMode.getDisplayName());
                currenttip.add("\u00A77Press keybind to cycle");
                return currenttip;
            }

            // Check if hovering over aspect icons
            if (recipe < arecipes.size()) {
                CachedRecipe cr = arecipes.get(recipe);
                if (cr instanceof CachedAspectRecipe) {
                    CachedAspectRecipe car = (CachedAspectRecipe) cr;
                    GridPosition aspectPos = getAspectPosition(car.gridIndex);

                    // Check if mouse is over aspect icon (16x16 area)
                    if (mouseX >= aspectPos.x && mouseX < aspectPos.x + 16
                        && mouseY >= aspectPos.y
                        && mouseY < aspectPos.y + 16) {
                        currenttip.add("\u00A7" + getAspectColorCode(car.aspect) + car.aspect.getName());
                        currenttip.add("\u00A77Amount: " + car.aspectAmount);
                        return currenttip;
                    }
                }
            }
        }

        return super.handleTooltip(gui, currenttip, recipe);
    }

    @Optional.Method(modid = "Thaumcraft")
    private void buildCache() {
        if (cacheBuilt) {
            return;
        }

        ThaumicJade.LOG.info("Building aspect to items cache for NEI...");
        aspectToItemsCache.clear();

        // Scan all items
        for (Object obj : Item.itemRegistry) {
            if (obj instanceof Item) {
                Item item = (Item) obj;

                try {
                    List<ItemStack> subItems = new ArrayList<>();
                    item.getSubItems(item, null, subItems);

                    if (subItems.isEmpty()) {
                        subItems.add(new ItemStack(item, 1, 0));
                    }

                    for (ItemStack stack : subItems) {
                        if (stack != null) {
                            AspectList aspects = ThaumcraftApiHelper.getObjectAspects(stack);
                            if (aspects != null && aspects.size() > 0) {
                                for (Aspect aspect : aspects.getAspects()) {
                                    List<ItemStack> items = aspectToItemsCache.get(aspect);
                                    if (items == null) {
                                        items = new ArrayList<>();
                                        aspectToItemsCache.put(aspect, items);
                                    }
                                    ItemStack copy = stack.copy();
                                    copy.stackSize = aspects.getAmount(aspect);
                                    items.add(copy);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    // Skip items that fail
                }
            }
        }

        // Sort each list by aspect amount (descending)
        for (List<ItemStack> items : aspectToItemsCache.values()) {
            Collections.sort(items, new Comparator<ItemStack>() {

                @Override
                public int compare(ItemStack a, ItemStack b) {
                    return Integer.compare(b.stackSize, a.stackSize);
                }
            });
        }

        cacheBuilt = true;
        ThaumicJade.LOG.info("Built cache for " + aspectToItemsCache.size() + " aspects");
    }

    public static void clearCache() {
        cacheBuilt = false;
        aspectToItemsCache.clear();
    }

    // Public method to cycle sort mode (called by keybind)
    public static void cycleSortMode() {
        currentSortMode = currentSortMode.next();
        Config.aspectSortMode = currentSortMode.name();
        cacheBuilt = false; // Force rebuild
        ThaumicJade.LOG.info("Sort mode changed to: " + currentSortMode.getDisplayName());
    }

    private String getAspectColorCode(Aspect aspect) {
        int color = aspect.getColor();
        if ((color & 0xFF0000) > 0x800000) return "c";
        if ((color & 0x00FF00) > 0x008000) return "a";
        if ((color & 0x0000FF) > 0x000080) return "9";
        if ((color & 0xFFFF00) > 0x808000) return "e";
        if ((color & 0xFF00FF) > 0x800080) return "d";
        if ((color & 0x00FFFF) > 0x008080) return "b";
        return "7";
    }
}
