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

public class HologramEditMenu {

    public static void open(Player player, RoyMineZone plugin, String zoneId) {
        ZoneManager.MineZone zone = plugin.getZoneManager().getZone(zoneId);
        if (zone == null) return;

        Inventory inv = Bukkit.createInventory(new MenuHolder(null, "HOLOGRAM_COMPLEX", zoneId), 54, "§dQuản Lý Hologram: " + zone.displayname);

        // Khung kính phân tách đồ họa
        ItemStack glass = new ItemStack(Material.PINK_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta(); if(gm != null) { gm.setDisplayName(" "); glass.setItemMeta(gm); }
        for (int i = 0; i < 9; i++) inv.setItem(i, glass);
        for (int i = 45; i < 54; i++) inv.setItem(i, glass);

        // --- HÀNG VĂN BẢN (TEXT HOLOGRAM - DÒNG 2 & 3) ---
        addSettingIcon(inv, 10, Material.WRITABLE_BOOK, "§bSửa Chữ Văn Bản (Text Content)", "§7Giá trị: §fBấm để sửa dòng chữ qua chat");
        addSettingIcon(inv, 11, Material.SPYGLASS, "§bKhoảng Cách Nhìn Text (Visibility Distance)", "§7Giá trị: §e" + zone.holoVisibilityDistance + " khối");
        addSettingIcon(inv, 12, Material.SUGAR, "§bPhóng To Văn Bản (Scale)", "§7Giá trị: §e" + zone.holoScale);
        addSettingIcon(inv, 13, Material.GLOW_ITEM_FRAME, "§bCăn Lề Chữ (Text Alignment)", "§7Giá trị: §e" + zone.holoAlignment, "§d⚡ Click để đổi LEFT / CENTER / RIGHT");
        addSettingIcon(inv, 14, Material.PAINTING, "§bMàu Nền Phông Chữ (Background)", "§7Giá trị: §e" + zone.holoBackground, "§d⚡ Click để mở bảng chọn màu sắc");
        addSettingIcon(inv, 15, Material.OAK_SIGN, "§bChế Độ Nhìn Xoay (Billboard)", "§7Giá trị: §e" + zone.holoBillboard, "§d⚡ Click để đổi CENTER / HORIZONTAL / VERTICAL / FIXED");
        addSettingIcon(inv, 16, Material.COMPASS, "§bĐộ Lệch Trục Cao (Offset)", "§7Giá trị: §e" + zone.holoOffset + " ô cao");
        addSettingIcon(inv, 19, Material.FEATHER, "§bĐộ Dốc Hướng (Pitch) & Hướng Xoay (Yaw) Chữ",
                "§7Yaw: §f" + zone.holoYaw + "° §7| Pitch: §f" + zone.holoPitch + "°",
                "§7• Click Trái: +1° | Click Phải: -1°", "§7• Shift+Trái: +10° | Shift+Phải: -10°");
        addSettingIcon(inv, 20, Material.INK_SAC, "§bĐổ Bóng Chữ (Text Shadow)", "§7Trạng thái: " + (zone.textShadow ? "§aBẬT" : "§cTẮT"), "§e👉 Click để đảo trạng thái");

        // --- HÀNG VẬT THỂ (MATERIAL HOLOGRAM - DÒNG 4 & 5) ---
        addSettingIcon(inv, 28, Material.DIAMOND, "§5Sửa Vật Thể Đại Diện (Material)", "§7Vật phẩm: §e" + zone.matHoloMaterial.name());
        addSettingIcon(inv, 29, Material.AMETHYST_SHARD, "§5Độ Phóng To Khối (Material Scale)", "§7Giá trị: §e" + zone.matHoloScale);
        addSettingIcon(inv, 30, Material.SPYGLASS, "§5Khoảng Cách Nhìn Khối (Visibility Distance)", "§7Giá trị: §e" + zone.matHoloVisibilityDistance + " khối");
        addSettingIcon(inv, 31, Material.OAK_SIGN, "§5Chế Độ Nhìn Khối (Billboard)", "§7Giá trị: §e" + zone.matHoloBillboard, "§d⚡ Click để đổi chế độ");
        addSettingIcon(inv, 32, Material.FEATHER, "§5Độ Dốc Khối (Pitch) & Hướng Xoay (Yaw) Khối",
                "§7Yaw: §f" + zone.matHoloYaw + "° §7| Pitch: §f" + zone.matHoloPitch + "°",
                "§7• Click Trái: +1° | Click Phải: -1°", "§7• Shift+Trái: +10° | Shift+Phải: -10°");
        addSettingIcon(inv, 33, Material.COMPASS, "§5Khoảng Cách Khối Và Chữ (Material Offset)", "§7Giá trị: §e" + zone.matHoloOffset + " ô");

        // Nút quay lại
        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta bm = back.getItemMeta(); bm.setDisplayName("§c§l⬅ QUAY LẠI MENU SỬA"); back.setItemMeta(bm);
        inv.setItem(49, back);

        player.openInventory(inv);
    }

    private static void addSettingIcon(Inventory inv, int slot, Material mat, String name, String... lores) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(lores));
        item.setItemMeta(meta);
        inv.setItem(slot, item);
    }
}