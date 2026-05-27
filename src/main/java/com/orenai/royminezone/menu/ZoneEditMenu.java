package com.orenai.royminezone.menu;

import com.orenai.royminezone.RoyMineZone;
import com.orenai.royminezone.manager.ZoneManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ZoneEditMenu {

    public static void open(Player player, RoyMineZone plugin, String zoneId) {
        ZoneManager.MineZone zone = plugin.getZoneManager().getZone(zoneId);
        if (zone == null) return;

        FileConfiguration menuCfg = plugin.getConfigManager().getMenuConfig();
        String title = plugin.getMessageManager().formatColor(menuCfg.getString("zone-edit.title").replace("%displayname%", zone.displayname));

        Inventory inv = Bukkit.createInventory(new MenuHolder(null, "EDIT", zoneId), 54, title);

        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta(); if(gm != null) { gm.setDisplayName(" "); glass.setItemMeta(gm); }
        for(int i = 0; i < 54; i++) {
            if (i < 9 || i >= 45 || i % 9 == 0 || i % 9 == 8) inv.setItem(i, glass);
        }

        // Làm sạch hoàn toàn dòng cờ WorldGuard trong Icon INFO
        ItemStack infoItem = new ItemStack(Material.COMPASS);
        ItemMeta infoMeta = infoItem.getItemMeta();
        infoMeta.setDisplayName("§6§lTHÔNG TIN TỔNG QUAN ZONE");
        List<String> infoLore = new ArrayList<>();
        infoLore.add("§7- ID Hệ thống: §f" + zone.id);
        infoLore.add("§7- Tên hiển thị: §f" + zone.displayname);
        infoLore.add("§7- Thời gian nạp (Reset): §f" + zone.resetTimeSeconds + "s (" + (zone.resetTimeEnabled ? "§aBật" : "§cTắt") + "§7)");
        infoLore.add("§7- Ngưỡng nạp phá hủy (%): §f" + zone.resetPercentTrigger + "% (" + (zone.resetPercentEnabled ? "§aBật" : "§cTắt") + "§7)");
        infoLore.add("§7- Vị trí góc 1 (Pos1): §b" + zone.pos1.getBlockX() + "," + zone.pos1.getY() + "," + zone.pos1.getZ());
        infoLore.add("§7- Vị trí góc 2 (Pos2): §b" + zone.pos2.getBlockX() + "," + zone.pos2.getY() + "," + zone.pos2.getZ());
        infoLore.add("§7- Danh sách khối quặng đang chạy:");
        for (Map.Entry<Material, Double> entry : zone.spawnBlocks.entrySet()) {
            infoLore.add("  §8• §e" + entry.getKey().name() + " §7-> §b" + entry.getValue() + "%");
        }
        infoLore.add("");
        infoLore.add("§a⚡ NHẤP CHUỘT ĐỂ DỊCH CHUYỂN ĐẾN TÂM ZONE");
        infoMeta.setLore(infoLore);
        infoItem.setItemMeta(infoMeta);
        inv.setItem(24, infoItem);

        setupSlot(inv, menuCfg, "zone-edit.items.displayname", Material.NAME_TAG, zone);
        setupSlot(inv, menuCfg, "zone-edit.items.reset", Material.CLOCK, zone);
        setupSlot(inv, menuCfg, "zone-edit.items.hologram", Material.ARMOR_STAND, zone);
        setupSlot(inv, menuCfg, "zone-edit.items.blocks", Material.DIAMOND_ORE, zone);
        setupSlot(inv, menuCfg, "zone-edit.items.remove", Material.LAVA_BUCKET, zone);

        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta bm = back.getItemMeta(); bm.setDisplayName("§c§l⬅ QUAY LẠI DANH SÁCH"); back.setItemMeta(bm);
        inv.setItem(49, back);

        player.openInventory(inv);
    }

    private static void setupSlot(Inventory inv, FileConfiguration menuCfg, String path, Material defMat, ZoneManager.MineZone zone) {
        if (!menuCfg.contains(path)) return;
        int slot = menuCfg.getInt(path + ".slot");
        ItemStack item = new ItemStack(defMat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(RoyMineZone.getInstance().getMessageManager().formatColor(menuCfg.getString(path + ".name")));
        List<String> lore = new ArrayList<>();
        for (String l : menuCfg.getStringList(path + ".lore")) {
            lore.add(RoyMineZone.getInstance().getMessageManager().formatColor(l
                    .replace("%displayname%", zone.displayname)
                    .replace("%reset_time_status%", zone.resetTimeEnabled ? "§aBật" : "§cTắt")
                    .replace("%reset_percent_status%", zone.resetPercentEnabled ? "§aBật" : "§cTắt")));
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
        inv.setItem(slot, item);
    }
}