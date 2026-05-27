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
import java.util.Map;

public class BlockAddMenu {
    public static void open(Player player, RoyMineZone plugin, String zoneId) {
        ZoneManager.MineZone zone = plugin.getZoneManager().getZone(zoneId);
        if (zone == null) return;

        Inventory inv = Bukkit.createInventory(new MenuHolder(null, "BLOCKS", zoneId), 54, "§0Thêm Block Vào Danh Sách");
        ItemStack glass = new ItemStack(Material.CYAN_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta(); gm.setDisplayName(" "); glass.setItemMeta(gm);

        for (int i = 0; i < 9; i++) inv.setItem(i, glass);

        ItemStack addIcon = new ItemStack(Material.HOPPER);
        ItemMeta am = addIcon.getItemMeta();
        am.setDisplayName("§a§lKÉO THẢ BLOCK VÀO ĐÂY");
        am.setLore(Arrays.asList("§7Hãy đặt khối từ túi đồ của bạn", "§7vào ô này để đăng ký loại block mới."));
        addIcon.setItemMeta(am);
        inv.setItem(4, addIcon);

        int slot = 9;
        for (Map.Entry<Material, Double> entry : zone.spawnBlocks.entrySet()) {
            if (slot >= 45) break;
            ItemStack block = new ItemStack(entry.getKey());
            ItemMeta bm = block.getItemMeta();
            bm.setDisplayName("§e" + entry.getKey().name());
            bm.setLore(Arrays.asList(
                    "§7Tỷ lệ spawn: §a" + entry.getValue() + "%",
                    "",
                    "§b⚡ Click Trái: Sửa tỷ lệ",
                    "§c⚡ Click Phải: Xóa vĩnh viễn khối"
            ));
            block.setItemMeta(bm);
            inv.setItem(slot++, block);
        }

        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta bm = back.getItemMeta(); bm.setDisplayName("§c§l⬅ QUAY LẠI MENU SỬA"); back.setItemMeta(bm);
        inv.setItem(49, back);

        player.openInventory(inv);
    }
}