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

public class ZoneListMenu {

    public static void open(Player player, RoyMineZone plugin, int page) {
        FileConfiguration menuCfg = plugin.getConfigManager().getMenuConfig();
        String title = plugin.getMessageManager().formatColor(menuCfg.getString("zone-list.title"));
        int size = menuCfg.getInt("zone-list.size", 45);

        Inventory inv = Bukkit.createInventory(new MenuHolder(null, "LIST", String.valueOf(page)), size, title);
        Material borderMat = Material.matchMaterial(menuCfg.getString("zone-list.border-material", "GRAY_STAINED_GLASS_PANE"));
        ItemStack border = new ItemStack(borderMat == null ? Material.GRAY_STAINED_GLASS_PANE : borderMat);
        ItemMeta bm = border.getItemMeta(); if(bm != null) { bm.setDisplayName(" "); border.setItemMeta(bm); }

        for (int i = 0; i < size; i++) {
            if (i < 9 || i >= size - 9 || i % 9 == 0 || i % 9 == 8) inv.setItem(i, border);
        }

        List<ZoneManager.MineZone> zones = new ArrayList<>(plugin.getZoneManager().getLoadedZones().values());
        int startSlot = 10;
        int itemsPerPage = 21;
        int index = page * itemsPerPage;

        Material slotMat = Material.matchMaterial(menuCfg.getString("zone-list.zone-item.material", "IRON_ORE"));

        int slot = startSlot;
        while (index < zones.size() && slot < size - 9) {
            if (slot % 9 == 0 || slot % 9 == 8) { slot++; continue; }

            ZoneManager.MineZone zone = zones.get(index);
            ItemStack zoneItem = new ItemStack(slotMat == null ? Material.IRON_ORE : slotMat);
            ItemMeta meta = zoneItem.getItemMeta();

            meta.setDisplayName(plugin.getMessageManager().formatColor(menuCfg.getString("zone-list.zone-item.name")
                    .replace("%displayname%", zone.displayname).replace("%id%", zone.id)));

            List<String> lore = new ArrayList<>();
            for (String l : menuCfg.getStringList("zone-list.zone-item.lore")) {
                lore.add(plugin.getMessageManager().formatColor(l
                        .replace("%world%", zone.pos1.getWorld().getName())
                        .replace("%pos1%", zone.pos1.getBlockX() + "," + zone.pos1.getBlockY() + "," + zone.pos1.getBlockZ())
                        .replace("%pos2%", zone.pos2.getBlockX() + "," + zone.pos2.getBlockY() + "," + zone.pos2.getBlockZ())
                        .replace("%reset_time%", String.valueOf(zone.resetTimeSeconds))
                        .replace("%percent%", String.valueOf(zone.resetPercentTrigger))
                ));
            }
            meta.setLore(lore);
            meta.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(plugin, "zone_id"), org.bukkit.persistence.PersistentDataType.STRING, zone.id);
            zoneItem.setItemMeta(meta);

            inv.setItem(slot, zoneItem);
            slot++; index++;
        }

        player.openInventory(inv);
    }
}