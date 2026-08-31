package com.orenai.royminezone.menu;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class HologramBackgroundMenu {
    public static void open(Player player, String zoneId) {
        Inventory inv = Bukkit.createInventory(new MenuHolder(null, "BG_COLOR", zoneId), 54, "§0Chọn Màu Nền Văn Bản");

        inv.setItem(20, createColorNode(Material.GLASS, "ALPHA_ZERO", "§fTrong Suốt Tuyệt Đối"));
        inv.setItem(21, createColorNode(Material.RED_WOOL, "RED", "§cMàu Đỏ Thuần"));
        inv.setItem(22, createColorNode(Material.BLUE_WOOL, "BLUE", "§bMàu Xanh Dương"));
        inv.setItem(23, createColorNode(Material.GREEN_WOOL, "GREEN", "§aMàu Xanh Lá"));
        inv.setItem(24, createColorNode(Material.BLACK_WOOL, "BLACK_TRANSLUCENT", "§0Màu Đen Mờ Tiêu Chuẩn"));

        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta bm = back.getItemMeta(); bm.setDisplayName("§c§l⬅ LÙI LẠI MENU HOLOGRAM"); back.setItemMeta(bm);
        inv.setItem(49, back);

        player.openInventory(inv);
    }

    private static ItemStack createColorNode(Material mat, String code, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta m = item.getItemMeta();
        if (m != null) {
            m.setDisplayName(name);
            m.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(com.orenai.royminezone.RoyMineZone.getInstance(), "bg_color_code"), org.bukkit.persistence.PersistentDataType.STRING, code);
            item.setItemMeta(m);
        }
        return item;
    }
}