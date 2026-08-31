package com.orenai.royminezone.listener;

import com.orenai.royminezone.RoyMineZone;
import com.orenai.royminezone.manager.DataManager;
import com.orenai.royminezone.manager.ZoneManager;
import com.orenai.royminezone.menu.*;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class PlayerListener implements Listener {

    private final RoyMineZone plugin;
    public PlayerListener(RoyMineZone plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
                event.getFrom().getBlockY() == event.getTo().getBlockY() &&
                event.getFrom().getBlockZ() == event.getTo().getBlockZ()) return;

        Player p = event.getPlayer();
        for (ZoneManager.MineZone zone : plugin.getZoneManager().getLoadedZones().values()) {
            boolean isInside = plugin.getZoneManager().isInside(event.getTo(), zone.pos1, zone.pos2);
            boolean wasInside = zone.playersInside.contains(p.getUniqueId());

            if (isInside && !wasInside) {
                zone.playersInside.add(p.getUniqueId());
                plugin.getResetManager().sendNotificationToPlayer(p, zone, true, event.getTo());
            } else if (!isInside && wasInside) {
                zone.playersInside.remove(p.getUniqueId());
                plugin.getResetManager().sendNotificationToPlayer(p, zone, false, event.getTo());
            }
        }
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder)) return;

        MenuHolder holder = (MenuHolder) event.getInventory().getHolder();
        Player player = (Player) event.getWhoClicked();
        String id = holder.getTargetId();
        ZoneManager.MineZone zone = plugin.getZoneManager().getZone(id);

        if (holder.getMenuType().equals("BLOCKS")) {
            event.setCancelled(true);
            if (event.getSlot() == 49) { ZoneEditMenu.open(player, plugin, id); return; }

            if (event.getSlot() == 4) {
                ItemStack heldOnCursor = event.getCursor();
                if (heldOnCursor != null && heldOnCursor.getType() != Material.AIR) {
                    if (heldOnCursor.getType().isBlock()) {
                        if (zone != null) {
                            zone.spawnBlocks.putIfAbsent(heldOnCursor.getType(), 10.0);
                            plugin.getZoneManager().saveZones();
                            player.sendMessage(plugin.getMessageManager().getMessage("block-added").replace("%material%", heldOnCursor.getType().name()));
                        }
                        BlockAddMenu.open(player, plugin, id);
                    } else {
                        player.sendMessage(plugin.getMessageManager().getMessage("invalid-material"));
                    }
                }
                return;
            }

            if (event.getRawSlot() >= 54 && event.isShiftClick()) {
                ItemStack shiftItem = event.getCurrentItem();
                if (shiftItem != null && shiftItem.getType().isBlock()) {
                    if (zone != null) {
                        zone.spawnBlocks.putIfAbsent(shiftItem.getType(), 10.0);
                        plugin.getZoneManager().saveZones();
                        player.sendMessage(plugin.getMessageManager().getMessage("block-added").replace("%material%", shiftItem.getType().name()));
                    }
                    BlockAddMenu.open(player, plugin, id);
                }
                return;
            }

            if (event.getSlot() >= 9 && event.getSlot() < 45 && zone != null) {
                ItemStack clicked = event.getCurrentItem();
                if (clicked != null && clicked.getType() != Material.AIR) {
                    Material mat = clicked.getType();
                    if (event.isLeftClick()) {
                        plugin.getDataManager().getSession(player).chatState = DataManager.ChatState.ADD_BLOCK_RATE;
                        plugin.getDataManager().getSession(player).targetZoneId = id;
                        plugin.getDataManager().getSession(player).contextData = mat;
                        player.closeInventory();
                        player.sendMessage(plugin.getMessageManager().getMessage("chat-input-prompt"));
                    } else if (event.isRightClick()) {
                        zone.spawnBlocks.remove(mat);
                        plugin.getZoneManager().saveZones();
                        BlockAddMenu.open(player, plugin, id);
                    }
                }
            }
            return;
        }

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (event.getSlot() == 49 && !holder.getMenuType().equals("LIST")) {
            if (holder.getMenuType().equals("EDIT")) ZoneListMenu.open(player, plugin, 0);
            else if (holder.getMenuType().equals("BG_COLOR")) HologramEditMenu.open(player, plugin, id);
            else ZoneEditMenu.open(player, plugin, id);
            return;
        }

        switch (holder.getMenuType()) {
            case "LIST":
                if (clicked.hasItemMeta()) {
                    org.bukkit.NamespacedKey zKey = new org.bukkit.NamespacedKey(plugin, "zone_id");
                    String zId = clicked.getItemMeta().getPersistentDataContainer().get(zKey, org.bukkit.persistence.PersistentDataType.STRING);
                    if (zId == null || zId.isEmpty()) return;
                    if (event.isLeftClick()) ZoneEditMenu.open(player, plugin, zId);
                    else if (event.isRightClick()) player.performCommand("rmz teleport " + zId);
                }
                break;

            case "EDIT":
                if (event.getSlot() == 19) {
                    openChatInput(player, DataManager.ChatState.EDIT_DISPLAYNAME, id);
                } else if (event.getSlot() == 20) {
                    ResetEditMenu.open(player, plugin, id);
                } else if (event.getSlot() == 21) {
                    HologramEditMenu.open(player, plugin, id);
                } else if (event.getSlot() == 23) {
                    BlockAddMenu.open(player, plugin, id);
                }
                break;

            case "RESET_MENU":
                if (zone == null) return;
                if (event.getSlot() == 20) {
                    if (event.isLeftClick()) {
                        zone.resetTimeEnabled = !zone.resetTimeEnabled;
                        plugin.getZoneManager().saveZones();
                        ResetEditMenu.open(player, plugin, id);
                    } else if (event.isRightClick()) {
                        openChatInput(player, DataManager.ChatState.EDIT_TIMER, id);
                    }
                } else if (event.getSlot() == 24) {
                    if (event.isLeftClick()) {
                        zone.resetPercentEnabled = !zone.resetPercentEnabled;
                        plugin.getZoneManager().saveZones();
                        ResetEditMenu.open(player, plugin, id);
                    } else if (event.isRightClick()) {
                        openChatInput(player, DataManager.ChatState.EDIT_PERCENT, id);
                    }
                }
                break;

            case "HOLOGRAM_COMPLEX":
                if (zone == null) return;
                if (event.getSlot() == 10) openChatInput(player, DataManager.ChatState.EDIT_TEXT_RAW, id);
                if (event.getSlot() == 11) openChatInput(player, DataManager.ChatState.EDIT_TEXT_DISTANCE, id);
                if (event.getSlot() == 12) openChatInput(player, DataManager.ChatState.EDIT_TEXT_SCALE, id);
                if (event.getSlot() == 13) {
                    List<String> aligns = Arrays.asList("CENTER", "LEFT", "RIGHT");
                    zone.holoAlignment = aligns.get((aligns.indexOf(zone.holoAlignment) + 1) % aligns.size());
                    rebuildHoloAndOpenMenu(zone, player);
                }
                if (event.getSlot() == 14) HologramBackgroundMenu.open(player, id);
                if (event.getSlot() == 15) {
                    List<String> bills = Arrays.asList("CENTER", "HORIZONTAL", "VERTICAL", "FIXED");
                    zone.holoBillboard = bills.get((bills.indexOf(zone.holoBillboard) + 1) % bills.size());
                    rebuildHoloAndOpenMenu(zone, player);
                }
                if (event.getSlot() == 16) openChatInput(player, DataManager.ChatState.EDIT_TEXT_OFFSET, id);
                if (event.getSlot() == 19) {
                    float delta = event.isShiftClick() ? 10.0f : 1.0f;
                    if (event.isRightClick()) delta = -delta;
                    zone.holoYaw += delta; zone.holoPitch += delta;
                    rebuildHoloAndOpenMenu(zone, player);
                }
                if (event.getSlot() == 20) {
                    zone.textShadow = !zone.textShadow;
                    rebuildHoloAndOpenMenu(zone, player);
                }

                if (event.getSlot() == 28) openChatInput(player, DataManager.ChatState.EDIT_MAT_TYPE, id);
                if (event.getSlot() == 29) openChatInput(player, DataManager.ChatState.EDIT_MAT_SCALE, id);
                if (event.getSlot() == 30) openChatInput(player, DataManager.ChatState.EDIT_MAT_DISTANCE, id);
                if (event.getSlot() == 31) {
                    List<String> bills = Arrays.asList("CENTER", "HORIZONTAL", "VERTICAL", "FIXED");
                    zone.matHoloBillboard = bills.get((bills.indexOf(zone.matHoloBillboard) + 1) % bills.size());
                    rebuildHoloAndOpenMenu(zone, player);
                }
                if (event.getSlot() == 32) {
                    float delta = event.isShiftClick() ? 10.0f : 1.0f;
                    if (event.isRightClick()) delta = -delta;
                    zone.matHoloYaw += delta; zone.matHoloPitch += delta;
                    rebuildHoloAndOpenMenu(zone, player);
                }
                if (event.getSlot() == 33) openChatInput(player, DataManager.ChatState.EDIT_MAT_OFFSET, id);
                break;

            case "BG_COLOR":
                if (zone == null) return;
                if (clicked.hasItemMeta()) {
                    org.bukkit.NamespacedKey bgKey = new org.bukkit.NamespacedKey(plugin, "bg_color_code");
                    String colorCode = clicked.getItemMeta().getPersistentDataContainer().get(bgKey, org.bukkit.persistence.PersistentDataType.STRING);
                    if (colorCode != null && !colorCode.isEmpty()) {
                        zone.holoBackground = colorCode;
                        rebuildHoloAndOpenMenu(zone, player);
                    }
                }
                break;
        }
    }

    private void openChatInput(Player p, DataManager.ChatState state, String id) {
        plugin.getDataManager().getSession(p).chatState = state;
        plugin.getDataManager().getSession(p).targetZoneId = id;
        p.closeInventory();
        p.sendMessage(plugin.getMessageManager().getMessage("chat-input-prompt"));
    }

    private void rebuildHoloAndOpenMenu(ZoneManager.MineZone zone, Player p) {
        plugin.getZoneManager().saveZones();
        plugin.getHologramManager().spawnHologramEntities(zone);
        HologramEditMenu.open(p, plugin, zone.id);
    }

    @EventHandler(priority = org.bukkit.event.EventPriority.LOWEST, ignoreCancelled = false)
    public void onWandInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!player.hasPermission("royminezone.admin")) return;
        if (event.getHand() != null && event.getHand() == org.bukkit.inventory.EquipmentSlot.OFF_HAND) return;

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR) return;

        FileConfiguration config = plugin.getConfigManager().getConfig();
        String matStr = config.getString("wand.material", "WOODEN_AXE").toUpperCase().trim().replace("MINECRAFT:", "");
        Material wandMat = Material.matchMaterial(matStr);
        if (wandMat == null) wandMat = Material.WOODEN_AXE;

        if (hand.getType() != wandMat) return;

        boolean isWand = false;
        org.bukkit.NamespacedKey wandKey = new org.bukkit.NamespacedKey(plugin, "rmz_wand_item");

        if (hand.hasItemMeta() && hand.getItemMeta().getPersistentDataContainer().has(wandKey, org.bukkit.persistence.PersistentDataType.BOOLEAN)) {
            isWand = true;
        } else {
            if (hand.hasItemMeta() && hand.getItemMeta().hasDisplayName()) {
                String plainHandName = org.bukkit.ChatColor.stripColor(hand.getItemMeta().getDisplayName());
                String plainConfigName = org.bukkit.ChatColor.stripColor(plugin.getMessageManager().formatColor(config.getString("wand.name", "&e&lRoyMineZone Wand")));
                if (plainHandName.equalsIgnoreCase(plainConfigName)) {
                    isWand = true;
                }
            }
        }

        if (!isWand) return;

        if (event.getAction() == Action.LEFT_CLICK_BLOCK && event.getClickedBlock() != null) {
            event.setCancelled(true);
            plugin.getDataManager().getSession(player).pos1 = event.getClickedBlock().getLocation();
            player.sendMessage(plugin.getMessageManager().getMessage("pos1-set")
                    .replace("%pos1%", event.getClickedBlock().getX() + "," + event.getClickedBlock().getY() + "," + event.getClickedBlock().getZ()));
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
            event.setCancelled(true);
            plugin.getDataManager().getSession(player).pos2 = event.getClickedBlock().getLocation();
            player.sendMessage(plugin.getMessageManager().getMessage("pos2-set")
                    .replace("%pos2%", event.getClickedBlock().getX() + "," + event.getClickedBlock().getY() + "," + event.getClickedBlock().getZ()));
        }
    }

    @EventHandler(priority = org.bukkit.event.EventPriority.HIGHEST)
    public void onFarmlandCropInteract(PlayerInteractEvent event) {
        if (plugin.getFarmlandManager() == null) return;
        if (event.getClickedBlock() == null) return;

        org.bukkit.block.Block block = event.getClickedBlock();

        // Check if the clicked block is a crop in a farmland zone
        com.orenai.royminezone.manager.FarmlandManager.FarmlandZone zone =
                plugin.getFarmlandManager().getFarmlandZoneAt(block.getLocation());
        if (zone == null) return;

        if (!zone.cropBlocks.containsKey(block.getLocation())) return;

        if (!plugin.getFarmlandManager().isConfiguredCrop(block.getType())) return;

        // If WorldGuard or another plugin cancelled the event, we uncancel it so players can interact (e.g. use bone meal)
        if (event.isCancelled()) {
            event.setCancelled(false);
            event.setUseInteractedBlock(org.bukkit.event.Event.Result.ALLOW);
            event.setUseItemInHand(org.bukkit.event.Event.Result.ALLOW);
        }
    }
}