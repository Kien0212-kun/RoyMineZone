package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class ResetManager {

    private final RoyMineZone plugin;
    private BukkitTask timerTask;
    private final Map<String, BossBar> activeBars = new HashMap<>();

    public ResetManager(RoyMineZone plugin) { this.plugin = plugin; }

    public void startTasks() {
        timerTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (ZoneManager.MineZone zone : plugin.getZoneManager().getLoadedZones().values()) {
                if (zone.resetTimeEnabled) {
                    zone.currentResetTimer--;

                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (p.getWorld().equals(zone.pos1.getWorld()) && plugin.getZoneManager().isInside(p.getLocation(), zone.pos1, zone.pos2)) {
                            sendNotificationToPlayer(p, zone, zone.currentResetTimer <= 10 && zone.currentResetTimer > 0, p.getLocation());
                        } else {
                            BossBar bar = activeBars.get(zone.id);
                            if (bar != null) bar.removePlayer(p);
                        }
                    }

                    if (zone.currentResetTimer <= 0) {
                        triggerReset(zone);
                        continue;
                    }
                }
                plugin.getHologramManager().updateHologramText(zone);
            }
        }, 20L, 20L);
    }

    public void stopTasks() {
        if (timerTask != null) timerTask.cancel();
        activeBars.values().forEach(BossBar::removeAll);
        activeBars.clear();
    }

    public void checkPercentReset(ZoneManager.MineZone zone) {
        if (!zone.resetPercentEnabled) return;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            int currentBlocks = 0;
            org.bukkit.World w = zone.pos1.getWorld();
            for (int x = Math.min(zone.pos1.getBlockX(), zone.pos2.getBlockX()); x <= Math.max(zone.pos1.getBlockX(), zone.pos2.getBlockX()); x++) {
                for (int y = Math.min(zone.pos1.getBlockY(), zone.pos2.getBlockY()); y <= Math.max(zone.pos1.getBlockY(), zone.pos2.getBlockY()); y++) {
                    for (int z = Math.min(zone.pos1.getBlockZ(), zone.pos2.getBlockZ()); z <= Math.max(zone.pos1.getBlockZ(), zone.pos2.getBlockZ()); z++) {
                        if (w.getBlockAt(x, y, z).getType() != Material.AIR) currentBlocks++;
                    }
                }
            }
            double currentPercent = zone.initialBlockCount == 0 ? 0.0 : ((double) currentBlocks / zone.initialBlockCount) * 100.0;
            if (currentPercent <= zone.resetPercentTrigger) {
                Bukkit.getScheduler().runTask(plugin, () -> triggerReset(zone));
            }
        });
    }

    public void triggerReset(ZoneManager.MineZone zone) {
        zone.currentResetTimer = zone.resetTimeSeconds;
        String broadcastMsg = plugin.getMessageManager().getMessage("reset-broadcast").replace("%displayname%", zone.displayname);

        zone.pos1.getWorld().getPlayers().forEach(p -> {
            if (plugin.getZoneManager().isInside(p.getLocation(), zone.pos1, zone.pos2)) p.sendMessage(broadcastMsg);
        });

        plugin.getZoneManager().safeTeleportPlayersUpward(zone);
        Material defMat = Material.matchMaterial(plugin.getConfigManager().getConfig().getString("default-block", "MINECRAFT:STONE"));

        plugin.getFaweManager().fillZoneBlocks(zone.pos1, zone.pos2, zone.spawnBlocks, defMat == null ? Material.STONE : defMat, () -> {
            plugin.getHologramManager().updateHologramText(zone);
            BossBar bar = activeBars.remove(zone.id);
            if (bar != null) bar.removeAll();
        });
    }

    public void sendNotificationToPlayer(Player p, ZoneManager.MineZone zone, boolean forcedShow, Location checkLoc) {
        try {
            FileConfiguration config = plugin.getConfigManager().getConfig();
            if (!p.getWorld().equals(zone.pos1.getWorld()) || !plugin.getZoneManager().isInside(checkLoc, zone.pos1, zone.pos2)) {
                BossBar bar = activeBars.get(zone.id);
                if (bar != null) bar.removePlayer(p);
                return;
            }

            String bMsg = plugin.getMessageManager().formatColor(config.getString("notification.boss-bar.message")
                    .replace("%displayname%", zone.displayname).replace("%reset_time%", String.valueOf(zone.currentResetTimer)));

            // BOSSBAR
            if (config.getBoolean("notification.boss-bar.enabled", true)) {
                BossBar bar = activeBars.computeIfAbsent(zone.id, k -> {
                    BarColor color;
                    try {
                        color = BarColor.valueOf(config.getString("notification.boss-bar.color", "RED").toUpperCase());
                    } catch (IllegalArgumentException e) { color = BarColor.RED; }

                    String styleStr = config.getString("notification.boss-bar.style", "SOLID").toUpperCase();
                    if (styleStr.equals("PROGRESS")) styleStr = "SOLID";
                    if (styleStr.startsWith("NOTCHED_")) styleStr = styleStr.replace("NOTCHED_", "SEGMENTED_");

                    BarStyle style;
                    try { style = BarStyle.valueOf(styleStr); } catch (IllegalArgumentException e) { style = BarStyle.SOLID; }

                    return Bukkit.createBossBar(bMsg, color, style);
                });

                bar.setTitle(bMsg);
                double progress = zone.resetTimeSeconds <= 0 ? 1.0 : (double) zone.currentResetTimer / zone.resetTimeSeconds;
                bar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
                if (!bar.getPlayers().contains(p)) bar.addPlayer(p);
            }

            // GỬI THÔNG BÁO DẠNG ACTION BAR & TITLE FRAME
            if (forcedShow) {
                if (config.getBoolean("notification.action-bar.enabled", true)) {
                    p.sendActionBar(plugin.getMessageManager().formatColor(config.getString("notification.action-bar.message")
                            .replace("%displayname%", zone.displayname).replace("%reset_time%", String.valueOf(zone.currentResetTimer))));
                }

                if (config.getBoolean("notification.title.enabled", true)) {
                    String mainTitleText = config.getString("notification.title.main-title", "")
                            .replace("%displayname%", zone.displayname)
                            .replace("%reset_time%", String.valueOf(zone.currentResetTimer));

                    String subTitleText = config.getString("notification.title.sub-title", "")
                            .replace("%displayname%", zone.displayname)
                            .replace("%reset_time%", String.valueOf(zone.currentResetTimer));

                    p.sendTitle(plugin.getMessageManager().formatColor(mainTitleText),
                            plugin.getMessageManager().formatColor(subTitleText), 10, 40, 10);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Gặp lỗi nhỏ khi đồng bộ thông báo cho " + p.getName() + ": " + e.getMessage());
        }
    }

    public Map<String, BossBar> getActiveBars() { return activeBars; }
}