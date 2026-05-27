package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.MaxChangedBlocksException;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.function.pattern.RandomPattern;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;

import java.util.Map;

public class FAWEManager {

    private final RoyMineZone plugin;
    private boolean enabled = false;

    public FAWEManager(RoyMineZone plugin) {
        this.plugin = plugin;
        if (plugin.getServer().getPluginManager().getPlugin("FastAsyncWorldEdit") != null) {
            this.enabled = true;
        }
    }

    public void fillZoneBlocks(Location pos1, Location pos2, Map<Material, Double> blocksMap, Material defaultBlock, Runnable onComplete) {
        Location p1 = pos1.clone();
        Location p2 = pos2.clone();

        Runnable blockTask = () -> {
            com.sk89q.worldedit.world.World faweWorld = BukkitAdapter.adapt(p1.getWorld());
            BlockVector3 min = BlockVector3.at(Math.min(p1.getBlockX(), p2.getBlockX()),
                    Math.min(p1.getBlockY(), p2.getBlockY()),
                    Math.min(p1.getBlockZ(), p2.getBlockZ()));
            BlockVector3 max = BlockVector3.at(Math.max(p1.getBlockX(), p2.getBlockX()),
                    Math.max(p1.getBlockY(), p2.getBlockY()),
                    Math.max(p1.getBlockZ(), p2.getBlockZ()));

            CuboidRegion cuboid = new CuboidRegion(faweWorld, min, max);
            RandomPattern pattern = new RandomPattern();

            if (blocksMap == null || blocksMap.isEmpty()) {
                pattern.add(BukkitAdapter.adapt(defaultBlock.createBlockData()), 100.0);
            } else {
                double totalChance = 0;
                for (Map.Entry<Material, Double> entry : blocksMap.entrySet()) {
                    pattern.add(BukkitAdapter.adapt(entry.getKey().createBlockData()), entry.getValue());
                    totalChance += entry.getValue();
                }
                if (totalChance < 100.0) {
                    pattern.add(BukkitAdapter.adapt(defaultBlock.createBlockData()), 100.0 - totalChance);
                }
            }

            try (EditSession editSession = WorldEdit.getInstance().newEditSession(faweWorld)) {
                try {
                    editSession.setBlocks((com.sk89q.worldedit.regions.Region) cuboid, pattern);
                } catch (MaxChangedBlocksException e) {
                    plugin.getLogger().severe("Khong the dien block vi vuot qua gioi han cho phep cua WorldEdit: " + e.getMessage());
                }
            }

            // Xử lý callback sau khi chạy xong
            if (plugin.isEnabled()) {
                Bukkit.getScheduler().runTask(plugin, onComplete);
            } else {
                onComplete.run(); // Chạy trực tiếp đồng bộ nếu hệ thống đang disable
            }
        };

        // Nếu plugin đã/đang bị disable (trong onDisable), chạy đồng bộ ngay lập tức để không gọi Scheduler
        if (plugin.isEnabled()) {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, blockTask);
        } else {
            blockTask.run();
        }
    }
}