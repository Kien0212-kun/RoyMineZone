package com.orenai.royminezone.menu;

import com.orenai.royminezone.RoyMineZone;
import com.orenai.royminezone.manager.ZoneManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ResetEditMenu {
    public static void open(Player player, RoyMineZone plugin, String zoneId) {
        ZoneManager.MineZone zone = plugin.getZoneManager().getZone(zoneId);
        if (zone == null) return;

        Inventory inv = Bukkit.createInventory(new MenuHolder(null, "RESET_MENU", zoneId), 54, "§4Cấu Hình Tiến Trình Reset");

        ItemStack timeItem = new ItemStack(Material.CLOCK);
        ItemMeta tm = timeItem.getItemMeta();
        tm.setDisplayName("§eReset Định Thời (By Time)");
        tm.setLore(Arrays.asList(
                "§7Trạng thái kích hoạt: " + (zone.resetTimeEnabled ? "§aBẬT" : "§cTẮT"),
                "§7Thời gian cấu hình: §f" + zone.resetTimeSeconds + " giây",
                "",
                "§a⚡ CHUỘT TRÁI: Bật/Tắt điều kiện này",
                "§b⚡ CHUỘT PHẢI: Gõ số giây nạp mới qua chat"
        ));
        timeItem.setItemMeta(tm);
        inv.setItem(20, timeItem);

        ItemStack pctItem = new ItemStack(Material.REDSTONE_TORCH);
        ItemMeta pm = pctItem.getItemMeta();
        pm.setDisplayName("§eReset Khối Lượng (By Percent)");
        pm.setLore(Arrays.asList(
                "§7Trạng thái kích hoạt: " + (zone.resetPercentEnabled ? "§aBẬT" : "§cTẮT"),
                "§7Ngưỡng phá hủy tối thiểu: §f" + zone.resetPercentTrigger + "%",
                "",
                "§a⚡ CHUỘT TRÁI: Bật/Tắt điều kiện này",
                "§b⚡ CHUỘT PHẢI: Gõ tỷ lệ phần trăm qua chat (1-100)"
        ));
        pctItem.setItemMeta(pm);
        inv.setItem(24, pctItem);

        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta bm = back.getItemMeta(); bm.setDisplayName("§c§l⬅ QUAY LẠI MENU SỬA"); back.setItemMeta(bm);
        inv.setItem(49, back);

        player.openInventory(inv);
    }
}