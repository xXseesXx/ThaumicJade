package com.xXseesXx.thaumicjade;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.Optional;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

public class ThaumicJadeWailaDataProvider implements IWailaDataProvider {

    @Optional.Method(modid = "Waila")
    public static void callbackRegister(IWailaRegistrar registrar) {
        ThaumicJadeWailaDataProvider provider = new ThaumicJadeWailaDataProvider();

        registrar.registerBodyProvider(provider, Block.class);
        registrar.addConfig("ThaumicJade", "thaumicjade.aspects", "Show Thaumcraft Aspects");
    }

    @Override
    @Optional.Method(modid = "Waila")
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    @Optional.Method(modid = "Waila")
    public List<String> getWailaHead(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currenttip;
    }

    @Override
    @Optional.Method(modid = "Waila")
    public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        if (!config.getConfig("thaumicjade.aspects")) {
            return currenttip;
        }

        if (!Config.enableThaumcraftTooltips) {
            return currenttip;
        }

        try {
            Block block = accessor.getBlock();
            int metadata = accessor.getMetadata();
            World world = accessor.getWorld();

            // Create an ItemStack from the block to get aspects
            ItemStack blockStack = new ItemStack(block, 1, metadata);

            if (blockStack != null) {
                AspectList aspects = ThaumcraftApiHelper.getObjectAspects(blockStack);

                if (aspects != null && aspects.size() > 0) {
                    currenttip.add("§6Aspects:");

                    for (Aspect aspect : aspects.getAspects()) {
                        int amount = aspects.getAmount(aspect);
                        if (amount > 0) {
                            String aspectName = aspect.getName();
                            currenttip
                                .add(String.format("  §%s%s§r §7x%d", getAspectColorCode(aspect), aspectName, amount));
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Silently catch errors
            ThaumicJade.LOG.debug("Failed to get Thaumcraft aspects for block: " + e.getMessage());
        }

        return currenttip;
    }

    @Override
    @Optional.Method(modid = "Waila")
    public List<String> getWailaTail(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return currenttip;
    }

    @Override
    @Optional.Method(modid = "Waila")
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x,
        int y, int z) {
        return tag;
    }

    @Optional.Method(modid = "Thaumcraft")
    private String getAspectColorCode(Aspect aspect) {
        // Get the aspect's color - Thaumcraft uses integer colors
        int color = aspect.getColor();

        // Convert to closest Minecraft color code
        if ((color & 0xFF0000) > 0x800000) return "c"; // Red
        if ((color & 0x00FF00) > 0x008000) return "a"; // Green
        if ((color & 0x0000FF) > 0x000080) return "9"; // Blue
        if ((color & 0xFFFF00) > 0x808000) return "e"; // Yellow
        if ((color & 0xFF00FF) > 0x800080) return "d"; // Magenta
        if ((color & 0x00FFFF) > 0x008080) return "b"; // Cyan

        return "7"; // Default to gray
    }
}
