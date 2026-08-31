package com.orenai.royminezone.command;

import com.orenai.royminezone.RoyMineZone;
import com.orenai.royminezone.manager.DataManager;
import com.orenai.royminezone.manager.ZoneManager;
import com.orenai.royminezone.menu.ZoneEditMenu;
import com.orenai.royminezone.menu.ZoneListMenu;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class MineCommand implements CommandExecutor, TabCompleter {

    private final RoyMineZone plugin;
    public MineCommand(RoyMineZone plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("royminezone.admin")) {
            sender.sendMessage(plugin.getMessageManager().getMessage("no-permission"));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            sender.sendMessage("§b======= RoyMineZone =======");
            sender.sendMessage("§7Tác giả: §fOreNai | §7Phiên bản: §f1.0.0");
            sender.sendMessage("§eLệnh: /rmz wand, create, edit, list, reload, reset, teleport, remove, save");
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equalsIgnoreCase("reload")) {
            plugin.getConfigManager().reloadAll();
            plugin.getMessageManager().reload();
            plugin.getZoneManager().loadZones();
            if (plugin.getFarmlandManager() != null) {
                plugin.getFarmlandManager().loadCropConfigs();
                plugin.getFarmlandManager().loadFarmlandZones();
                plugin.getFarmlandManager().scanLoadedCrops();
            }
            sender.sendMessage(plugin.getMessageManager().getMessage("reload-success"));
            return true;
        }

        if (sub.equalsIgnoreCase("remove")) {
            if (args.length < 2) { sender.sendMessage("§cCách dùng: /rmz remove <id> hoặc /rmz remove farmland <id>"); return true; }
            String id = args[1].toLowerCase();
            if (id.equalsIgnoreCase("farmland")) {
                if (args.length < 3) { sender.sendMessage("§cCách dùng: /rmz remove farmland <id>"); return true; }
                String farmId = args[2].toLowerCase();
                if (plugin.getFarmlandManager().getFarmlandZone(farmId) == null) {
                    sender.sendMessage("§cKhông tìm thấy Farmland Zone '" + farmId + "'.");
                    return true;
                }
                plugin.getFarmlandManager().removeFarmlandZone(farmId);
                sender.sendMessage("§aĐã xóa thành công Farmland Zone '" + farmId + "'.");
                return true;
            }
            if (plugin.getZoneManager().getZone(id) == null) {
                sender.sendMessage(plugin.getMessageManager().getMessage("zone-not-found").replace("%id%", id));
                return true;
            }
            plugin.getZoneManager().removeZone(id);
            sender.sendMessage(plugin.getMessageManager().getMessage("zone-removed").replace("%id%", id));
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().getMessage("only-player"));
            return true;
        }

        Player player = (Player) sender;

        switch (sub) {
            case "wand":
                FileConfiguration config = plugin.getConfigManager().getConfig();
                // SỬA LỖI ĐỒNG BỘ: Chuẩn hóa đọc tên vật liệu từ cấu hình
                String wandMatStr = config.getString("wand.material", "WOODEN_AXE").toUpperCase().trim().replace("MINECRAFT:", "");
                Material wandMaterial = Material.matchMaterial(wandMatStr);
                if (wandMaterial == null) wandMaterial = Material.WOODEN_AXE;

                ItemStack wand = new ItemStack(wandMaterial);
                ItemMeta wm = wand.getItemMeta();
                if (wm != null) {
                    wm.setDisplayName(plugin.getMessageManager().formatColor(config.getString("wand.name", "&e&lRoyMineZone Wand")));
                    wm.setLore(config.getStringList("wand.lore").stream().map(s -> plugin.getMessageManager().formatColor(s)).collect(Collectors.toList()));

                    org.bukkit.NamespacedKey wandKey = new org.bukkit.NamespacedKey(plugin, "rmz_wand_item");
                    wm.getPersistentDataContainer().set(wandKey, org.bukkit.persistence.PersistentDataType.BOOLEAN, true);

                    wand.setItemMeta(wm);
                }
                player.getInventory().addItem(wand);
                player.sendMessage(plugin.getMessageManager().getMessage("wand-given"));
                break;

            case "create":
                if (args.length < 2) { player.sendMessage("§cCách dùng: /rmz create <id> hoặc /rmz create farmland <id>"); return true; }
                String newId = args[1].toLowerCase();
                if (newId.equalsIgnoreCase("farmland")) {
                    if (args.length < 3) { player.sendMessage("§cCách dùng: /rmz create farmland <id>"); return true; }
                    String farmId = args[2].toLowerCase();
                    if (plugin.getZoneManager().getZone(farmId) != null || plugin.getFarmlandManager().getFarmlandZone(farmId) != null) {
                        player.sendMessage("§cID zone '" + farmId + "' đã tồn tại.");
                        return true;
                    }
                    DataManager.PlayerSession session = plugin.getDataManager().getSession(player);
                    if (session.pos1 == null || session.pos2 == null || !session.pos1.getWorld().equals(session.pos2.getWorld())) {
                        player.sendMessage(plugin.getMessageManager().getMessage("invalid-selection"));
                        return true;
                    }
                    plugin.getFarmlandManager().createFarmlandZone(farmId, session.pos1, session.pos2, player);
                    break;
                }
                if (plugin.getZoneManager().getZone(newId) != null) {
                    player.sendMessage(plugin.getMessageManager().getMessage("zone-exists").replace("%id%", newId));
                    return true;
                }
                DataManager.PlayerSession session = plugin.getDataManager().getSession(player);
                if (session.pos1 == null || session.pos2 == null || !session.pos1.getWorld().equals(session.pos2.getWorld())) {
                    player.sendMessage(plugin.getMessageManager().getMessage("invalid-selection"));
                    return true;
                }
                plugin.getZoneManager().createZone(newId, session.pos1, session.pos2);
                player.sendMessage(plugin.getMessageManager().getMessage("zone-created").replace("%id%", newId).replace("%displayname%", newId));
                break;

            case "edit":
                if (args.length < 2) { player.sendMessage("§cCách dùng: /rmz edit <id>"); return true; }
                String editId = args[1].toLowerCase();
                if (plugin.getZoneManager().getZone(editId) == null) {
                    player.sendMessage(plugin.getMessageManager().getMessage("zone-not-found").replace("%id%", editId));
                    return true;
                }
                ZoneEditMenu.open(player, plugin, editId);
                break;

            case "list":
                ZoneListMenu.open(player, plugin, 0);
                break;

            case "teleport":
                if (args.length < 2) { player.sendMessage("§cCách dùng: /rmz teleport <id>"); return true; }
                ZoneManager.MineZone targetZone = plugin.getZoneManager().getZone(args[1]);
                if (targetZone == null) {
                    player.sendMessage(plugin.getMessageManager().getMessage("zone-not-found").replace("%id%", args[1]));
                    return true;
                }
                Location center = plugin.getZoneManager().getHighestCenterLocation(targetZone.pos1, targetZone.pos2);
                player.teleport(center);
                player.sendMessage(plugin.getMessageManager().getMessage("teleport-success").replace("%displayname%", targetZone.displayname));
                break;

            case "reset":
                if (args.length < 2) { player.sendMessage("§cCách dùng: /rmz reset <id>"); return true; }
                ZoneManager.MineZone rZone = plugin.getZoneManager().getZone(args[1]);
                if (rZone == null) {
                    player.sendMessage(plugin.getMessageManager().getMessage("zone-not-found").replace("%id%", args[1]));
                    return true;
                }
                plugin.getResetManager().triggerReset(rZone);
                break;

            case "save":
                if (args.length < 2) { player.sendMessage("§cCách dùng: /rmz save farmland [id]"); return true; }
                String saveType = args[1].toLowerCase();
                if (saveType.equalsIgnoreCase("farmland")) {
                    if (args.length >= 3) {
                        String farmId = args[2].toLowerCase();
                        plugin.getFarmlandManager().saveFarmlandZone(farmId, player);
                    } else {
                        com.orenai.royminezone.manager.FarmlandManager.FarmlandZone locZone =
                                plugin.getFarmlandManager().getFarmlandZoneAt(player.getLocation());
                        if (locZone != null) {
                            plugin.getFarmlandManager().saveFarmlandZone(locZone.id, player);
                        } else {
                            player.sendMessage("§cBạn không đứng trong Farmland Zone nào. Hãy nhập ID: /rmz save farmland <id>");
                        }
                    }
                } else {
                    player.sendMessage("§cCách dùng: /rmz save farmland [id]");
                }
                break;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("info", "reload", "wand", "create", "edit", "list", "teleport", "reset", "remove", "save").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase())).collect(java.util.stream.Collectors.toList());
        }
        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("create")) {
                List<String> list = new ArrayList<>();
                list.add("farmland");
                list.addAll(plugin.getZoneManager().getLoadedZones().keySet());
                return list.stream().filter(s -> s.startsWith(args[1].toLowerCase())).collect(java.util.stream.Collectors.toList());
            }
            if (sub.equals("remove")) {
                List<String> list = new ArrayList<>();
                list.add("farmland");
                list.addAll(plugin.getZoneManager().getLoadedZones().keySet());
                return list.stream().filter(s -> s.startsWith(args[1].toLowerCase())).collect(java.util.stream.Collectors.toList());
            }
            if (sub.equals("save")) {
                return Collections.singletonList("farmland");
            }
            if (Arrays.asList("edit", "teleport", "reset").contains(sub)) {
                return plugin.getZoneManager().getLoadedZones().keySet().stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase())).collect(java.util.stream.Collectors.toList());
            }
        }
        if (args.length == 3) {
            String sub = args[0].toLowerCase();
            String type = args[1].toLowerCase();
            if (sub.equals("remove") && type.equals("farmland")) {
                return plugin.getFarmlandManager().getFarmlandZones().keySet().stream()
                        .filter(s -> s.startsWith(args[2].toLowerCase())).collect(java.util.stream.Collectors.toList());
            }
            if (sub.equals("save") && type.equals("farmland")) {
                return plugin.getFarmlandManager().getFarmlandZones().keySet().stream()
                        .filter(s -> s.startsWith(args[2].toLowerCase())).collect(java.util.stream.Collectors.toList());
            }
        }
        return new ArrayList<>();
    }
}