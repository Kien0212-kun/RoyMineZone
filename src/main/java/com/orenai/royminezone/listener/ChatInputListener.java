package com.orenai.royminezone.listener;

import com.orenai.royminezone.RoyMineZone;
import com.orenai.royminezone.manager.DataManager;
import com.orenai.royminezone.manager.ZoneManager;
import com.orenai.royminezone.menu.BlockAddMenu;
import com.orenai.royminezone.menu.HologramEditMenu;
import com.orenai.royminezone.menu.ResetEditMenu;
import com.orenai.royminezone.menu.ZoneEditMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Arrays;

public class ChatInputListener implements Listener {

    private final RoyMineZone plugin;
    public ChatInputListener(RoyMineZone plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        DataManager.PlayerSession session = plugin.getDataManager().getSession(player);
        if (session.chatState == DataManager.ChatState.NONE) return;

        event.setCancelled(true);
        String input = event.getMessage().trim();

        if (input.equalsIgnoreCase("cancel")) {
            session.chatState = DataManager.ChatState.NONE;
            player.sendMessage(plugin.getMessageManager().getMessage("chat-cancelled"));
            return;
        }

        String zoneId = session.targetZoneId;
        ZoneManager.MineZone zone = plugin.getZoneManager().getZone(zoneId);
        if (zone == null) { session.chatState = DataManager.ChatState.NONE; return; }

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            try {
                switch (session.chatState) {
                    case EDIT_DISPLAYNAME:
                        zone.displayname = input;
                        plugin.getZoneManager().saveZones();
                        plugin.getHologramManager().spawnHologramEntities(zone);
                        player.sendMessage("§aĐã cập nhật tên hiển thị của Zone thành công!");
                        ZoneEditMenu.open(player, plugin, zoneId);
                        break;

                    case ADD_BLOCK_RATE:
                        double rate = Double.parseDouble(input);
                        if (rate < 0.0 || rate > 100.0) throw new NumberFormatException();
                        Material targetMat = (Material) session.contextData;
                        if (targetMat != null) {
                            zone.spawnBlocks.put(targetMat, rate);
                            plugin.getZoneManager().saveZones();
                            player.sendMessage(plugin.getMessageManager().getMessage("rate-updated").replace("%percent%", String.valueOf(rate)));
                        }
                        BlockAddMenu.open(player, plugin, zoneId);
                        break;

                    case EDIT_TIMER:
                        zone.resetTimeSeconds = Integer.parseInt(input);
                        zone.currentResetTimer = zone.resetTimeSeconds;
                        plugin.getZoneManager().saveZones();
                        player.sendMessage("§aĐã cập nhật bộ đếm thời gian reset mỏ!");
                        ResetEditMenu.open(player, plugin, zoneId);
                        break;

                    case EDIT_PERCENT:
                        int pct = Integer.parseInt(input);
                        if (pct < 1 || pct > 100) throw new NumberFormatException();
                        zone.resetPercentTrigger = pct;
                        plugin.getZoneManager().saveZones();
                        player.sendMessage("§aĐã cập nhật ngưỡng phần trăm kích hoạt reset!");
                        ResetEditMenu.open(player, plugin, zoneId);
                        break;

                    case EDIT_TEXT_RAW:
                        zone.holoText = Arrays.asList(input.split("\\\\n"));
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_TEXT_DISTANCE:
                        zone.holoVisibilityDistance = Double.parseDouble(input);
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_TEXT_SCALE:
                        zone.holoScale = Double.parseDouble(input);
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_TEXT_OFFSET:
                        zone.holoOffset = Double.parseDouble(input);
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_MAT_TYPE:
                        Material mat = Material.matchMaterial(input.toUpperCase());
                        if (mat == null || !mat.isBlock()) { player.sendMessage("§cKhối vật phẩm không hợp lệ!"); return; }
                        zone.matHoloMaterial = mat;
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_MAT_SCALE:
                        zone.matHoloScale = Double.parseDouble(input);
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_MAT_DISTANCE:
                        zone.matHoloVisibilityDistance = Double.parseDouble(input);
                        openHoloMenu(zone, player);
                        break;

                    case EDIT_MAT_OFFSET:
                        zone.matHoloOffset = Double.parseDouble(input);
                        openHoloMenu(zone, player);
                        break;
                }
            } catch (NumberFormatException e) {
                player.sendMessage("§cĐịnh dạng dữ liệu số đã nhập không chính xác!");
            }
            session.chatState = DataManager.ChatState.NONE;
        });
    }

    private void openHoloMenu(ZoneManager.MineZone zone, Player player) {
        plugin.getZoneManager().saveZones();
        plugin.getHologramManager().spawnHologramEntities(zone);
        HologramEditMenu.open(player, plugin, zone.id);
    }
}