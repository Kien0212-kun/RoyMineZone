package com.orenai.royminezone.listener;

import com.orenai.royminezone.RoyMineZone;
import com.orenai.royminezone.manager.ZoneManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockListener implements Listener {

    private final RoyMineZone plugin;

    public BlockListener(RoyMineZone plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onFarmlandCropBreak(BlockBreakEvent event) {
        if (plugin.getFarmlandManager() == null) return;

        org.bukkit.block.Block block = event.getBlock();
        org.bukkit.entity.Player player = event.getPlayer();

        // Check if this block is in a farmland zone
        com.orenai.royminezone.manager.FarmlandManager.FarmlandZone zone =
                plugin.getFarmlandManager().getFarmlandZoneAt(block.getLocation());
        if (zone == null) return;

        // Check if it's a registered crop location
        if (!zone.cropBlocks.containsKey(block.getLocation())) {
            return;
        }

        // Check if the block's current material is a configured crop
        if (!plugin.getFarmlandManager().isConfiguredCrop(block.getType())) {
            return;
        }

        // If player is admin/OP, we do not cancel, so they can break/remove it
        if (player.hasPermission("royminezone.admin")) {
            return;
        }

        // For normal players, cancel the block break event so Minecraft doesn't destroy the block
        event.setCancelled(true);

        // Harvest the crop
        plugin.getFarmlandManager().handleHarvest(player, block);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        for (ZoneManager.MineZone zone : plugin.getZoneManager().getLoadedZones().values()) {
            if (zone.pos1.getWorld().equals(event.getBlock().getWorld())) {
                if (plugin.getZoneManager().isInside(event.getBlock().getLocation(), zone.pos1, zone.pos2)) {
                    if (zone.remainingBlocks > 0) {
                        zone.remainingBlocks--;
                    }
                    plugin.getResetManager().checkPercentReset(zone);
                    break;
                }
            }
        }
    }

    @EventHandler
    public void onChunkLoad(org.bukkit.event.world.ChunkLoadEvent event) {
        if (plugin.getFarmlandManager() == null) return;
        plugin.getFarmlandManager().checkCropsInChunk(event.getChunk());
    }
}