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

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        for (ZoneManager.MineZone zone : plugin.getZoneManager().getLoadedZones().values()) {
            if (zone.pos1.getWorld().equals(event.getBlock().getWorld())) {
                if (plugin.getZoneManager().isInside(event.getBlock().getLocation(), zone.pos1, zone.pos2)) {
                    plugin.getResetManager().checkPercentReset(zone);
                    break;
                }
            }
        }
    }
}