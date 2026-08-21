package com.xXseesXx.thaumicjade;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

public class ThaumicJadeTooltipHandler {

    @SubscribeEvent
    @Optional.Method(modid = "Thaumcraft")
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!Config.enableThaumcraftTooltips) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        ItemStack itemStack = event.itemStack;
        List<String> tooltip = event.toolTip;

        if (player == null || itemStack == null || tooltip == null) {
            return;
        }

        // Add Thaumcraft aspects from item
        addThaumcraftAspects(itemStack, tooltip, player);
    }

    @Optional.Method(modid = "Thaumcraft")
    private void addThaumcraftAspects(ItemStack itemStack, List<String> tooltip, EntityPlayer player) {
        try {
            AspectList aspects = ThaumcraftApiHelper.getObjectAspects(itemStack);

            if (aspects != null && aspects.size() > 0) {
                tooltip.add(""); // Empty line for spacing

                for (Aspect aspect : aspects.getAspects()) {
                    int amount = aspects.getAmount(aspect);
                    if (amount > 0) {
                        String aspectName = aspect.getName();
                        String aspectTag = aspect.getTag();
                        tooltip.add(
                            String.format("  \u00a7%s%s\u00a7r %d", getAspectColorCode(aspect), aspectName, amount));
                    }
                }
            }
        } catch (Exception e) {
            // Silently catch any errors - Thaumcraft API might not be fully available
            ThaumicJade.LOG.debug("Failed to get Thaumcraft aspects: " + e.getMessage());
        }
    }

    @Optional.Method(modid = "Thaumcraft")
    private String getAspectColorCode(Aspect aspect) {
        // Get the aspect's color - Thaumcraft uses integer colors
        int color = aspect.getColor();

        // Convert to closest Minecraft color code
        // This is a simplified mapping - you might want to enhance this
        if ((color & 0xFF0000) > 0x800000) return "c"; // Red
        if ((color & 0x00FF00) > 0x008000) return "a"; // Green
        if ((color & 0x0000FF) > 0x000080) return "9"; // Blue
        if ((color & 0xFFFF00) > 0x808000) return "e"; // Yellow
        if ((color & 0xFF00FF) > 0x800080) return "d"; // Magenta
        if ((color & 0x00FFFF) > 0x008080) return "b"; // Cyan

        return "7"; // Default to gray
    }
}
