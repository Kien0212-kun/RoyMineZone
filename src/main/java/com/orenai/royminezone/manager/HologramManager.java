package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class HologramManager {

    private final RoyMineZone plugin;
    private final NamespacedKey textKey;
    private final NamespacedKey itemKey;

    public HologramManager(RoyMineZone plugin) {
        this.plugin = plugin;
        this.textKey = new NamespacedKey(plugin, "rmz_hologram_text");
        this.itemKey = new NamespacedKey(plugin, "rmz_hologram_item");
    }

    public void spawnHologramEntities(ZoneManager.MineZone zone) {
        removeHologramEntities(zone.id);
        Location baseLoc = plugin.getZoneManager().getHighestCenterLocation(zone.pos1, zone.pos2);

        // --- TEXT DISPLAY ---
        Location textLoc = baseLoc.clone().add(0, zone.holoOffset, 0);
        textLoc.setYaw(zone.holoYaw);
        textLoc.setPitch(zone.holoPitch);

        textLoc.getWorld().spawn(textLoc, TextDisplay.class, entity -> {
            entity.getPersistentDataContainer().set(textKey, PersistentDataType.STRING, zone.id);
            entity.setBillboard(Display.Billboard.valueOf(zone.holoBillboard.toUpperCase()));
            entity.setViewRange((float) zone.holoVisibilityDistance);
            entity.setShadowed(zone.textShadow);

            float scaleVal = (float) zone.holoScale;
            entity.setTransformation(new Transformation(new Vector3f(0,0,0), new org.joml.Quaternionf(), new Vector3f(scaleVal, scaleVal, scaleVal), new org.joml.Quaternionf()));
            entity.setBackgroundColor(parseBackgroundColor(zone.holoBackground));
            entity.setAlignment(TextDisplay.TextAlignment.valueOf(zone.holoAlignment.toUpperCase()));
        });

        // --- ITEM DISPLAY ---
        Location itemLoc = baseLoc.clone().add(0, zone.matHoloOffset, 0);
        itemLoc.setYaw(zone.matHoloYaw);
        itemLoc.setPitch(zone.matHoloPitch);

        itemLoc.getWorld().spawn(itemLoc, ItemDisplay.class, entity -> {
            entity.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, zone.id);
            entity.setItemStack(new ItemStack(zone.matHoloMaterial));
            entity.setBillboard(Display.Billboard.valueOf(zone.matHoloBillboard.toUpperCase()));
            entity.setViewRange((float) zone.matHoloVisibilityDistance);

            float iscale = (float) zone.matHoloScale;
            entity.setTransformation(new Transformation(new Vector3f(0,0,0), new org.joml.Quaternionf(), new Vector3f(iscale, iscale, iscale), new org.joml.Quaternionf()));
        });

        updateHologramText(zone);
    }

    public void updateHologramText(ZoneManager.MineZone zone) {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntitiesByClass(TextDisplay.class)) {
                String id = entity.getPersistentDataContainer().get(textKey, PersistentDataType.STRING);
                if (zone.id.equalsIgnoreCase(id)) {
                    TextDisplay td = (TextDisplay) entity;
                    td.setShadowed(zone.textShadow);

                    List<String> lines = zone.holoText.isEmpty() ?
                            plugin.getConfigManager().getConfig().getStringList("default-hologram.text") : zone.holoText;
                    List<String> formatted = new ArrayList<>();

                    double pct = calculateRemainingPercent(zone, world);
                    for (String s : lines) {
                        String replaced = s.replace("%displayname%", zone.displayname)
                                .replace("%reset_time%", String.valueOf(zone.currentResetTimer))
                                .replace("%percent%", String.format("%.1f", pct));
                        formatted.add(plugin.getMessageManager().formatColor(replaced));
                    }
                    td.setText(String.join("\n", formatted));
                }
            }
        }
    }

    private double calculateRemainingPercent(ZoneManager.MineZone zone, World world) {
        int remainingBlocks = 0;
        for (int x = Math.min(zone.pos1.getBlockX(), zone.pos2.getBlockX()); x <= Math.max(zone.pos1.getBlockX(), zone.pos2.getBlockX()); x++) {
            for (int y = Math.min(zone.pos1.getBlockY(), zone.pos2.getBlockY()); y <= Math.max(zone.pos1.getBlockY(), zone.pos2.getBlockY()); y++) {
                for (int z = Math.min(zone.pos1.getBlockZ(), zone.pos2.getBlockZ()); z <= Math.max(zone.pos1.getBlockZ(), zone.pos2.getBlockZ()); z++) {
                    if (world.getBlockAt(x, y, z).getType() != Material.AIR) remainingBlocks++;
                }
            }
        }
        return zone.initialBlockCount == 0 ? 0.0 : ((double) remainingBlocks / zone.initialBlockCount) * 100.0;
    }

    private Color parseBackgroundColor(String bg) {
        if (bg.equalsIgnoreCase("ALPHA_ZERO")) return Color.fromARGB(0, 0, 0, 0);
        if (bg.equalsIgnoreCase("RED")) return Color.fromRGB(255, 0, 0);
        if (bg.equalsIgnoreCase("BLUE")) return Color.fromRGB(0, 0, 255);
        if (bg.equalsIgnoreCase("GREEN")) return Color.fromRGB(0, 255, 0);
        return Color.fromARGB(100, 0, 0, 0); // BLACK TRANSLUCENT
    }

    public void removeHologramEntities(String zoneId) {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntitiesByClass(TextDisplay.class)) {
                if (zoneId.equalsIgnoreCase(entity.getPersistentDataContainer().get(textKey, PersistentDataType.STRING))) entity.remove();
            }
            for (Entity entity : world.getEntitiesByClass(ItemDisplay.class)) {
                if (zoneId.equalsIgnoreCase(entity.getPersistentDataContainer().get(itemKey, PersistentDataType.STRING))) entity.remove();
            }
        }
    }
}