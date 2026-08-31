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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HologramManager {

    private final RoyMineZone plugin;
    private final NamespacedKey textKey;
    private final NamespacedKey itemKey;
    private final Map<String, UUID> textDisplayMap = new HashMap<>();
    private final Map<String, UUID> itemDisplayMap = new HashMap<>();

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

        TextDisplay textDisplay = textLoc.getWorld().spawn(textLoc, TextDisplay.class, entity -> {
            entity.getPersistentDataContainer().set(textKey, PersistentDataType.STRING, zone.id);
            entity.setBillboard(Display.Billboard.valueOf(zone.holoBillboard.toUpperCase()));
            entity.setViewRange((float) zone.holoVisibilityDistance);
            entity.setShadowed(zone.textShadow);

            float scaleVal = (float) zone.holoScale;
            entity.setTransformation(new Transformation(new Vector3f(0,0,0), new org.joml.Quaternionf(), new Vector3f(scaleVal, scaleVal, scaleVal), new org.joml.Quaternionf()));
            entity.setBackgroundColor(parseBackgroundColor(zone.holoBackground));
            entity.setAlignment(TextDisplay.TextAlignment.valueOf(zone.holoAlignment.toUpperCase()));
        });
        if (textDisplay != null) {
            textDisplayMap.put(zone.id, textDisplay.getUniqueId());
        }

        // --- ITEM DISPLAY ---
        Location itemLoc = baseLoc.clone().add(0, zone.matHoloOffset, 0);
        itemLoc.setYaw(zone.matHoloYaw);
        itemLoc.setPitch(zone.matHoloPitch);

        ItemDisplay itemDisplay = itemLoc.getWorld().spawn(itemLoc, ItemDisplay.class, entity -> {
            entity.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, zone.id);
            entity.setItemStack(new ItemStack(zone.matHoloMaterial));
            entity.setBillboard(Display.Billboard.valueOf(zone.matHoloBillboard.toUpperCase()));
            entity.setViewRange((float) zone.matHoloVisibilityDistance);

            float iscale = (float) zone.matHoloScale;
            entity.setTransformation(new Transformation(new Vector3f(0,0,0), new org.joml.Quaternionf(), new Vector3f(iscale, iscale, iscale), new org.joml.Quaternionf()));
        });
        if (itemDisplay != null) {
            itemDisplayMap.put(zone.id, itemDisplay.getUniqueId());
        }

        updateHologramText(zone);
    }

    public void updateHologramText(ZoneManager.MineZone zone) {
        UUID textUuid = textDisplayMap.get(zone.id);
        TextDisplay td = null;
        if (textUuid != null) {
            Entity ent = Bukkit.getEntity(textUuid);
            if (ent instanceof TextDisplay && ent.isValid()) {
                td = (TextDisplay) ent;
            }
        }

        if (td == null) {
            // Fallback search
            for (World world : Bukkit.getWorlds()) {
                for (Entity entity : world.getEntitiesByClass(TextDisplay.class)) {
                    String id = entity.getPersistentDataContainer().get(textKey, PersistentDataType.STRING);
                    if (zone.id.equalsIgnoreCase(id)) {
                        td = (TextDisplay) entity;
                        textDisplayMap.put(zone.id, td.getUniqueId());
                        break;
                    }
                }
                if (td != null) break;
            }
        }

        if (td != null) {
            td.setShadowed(zone.textShadow);
            List<String> lines = zone.holoText.isEmpty() ?
                    plugin.getConfigManager().getConfig().getStringList("default-hologram.text") : zone.holoText;
            List<String> formatted = new ArrayList<>();

            double pct = calculateRemainingPercent(zone);
            for (String s : lines) {
                String replaced = s.replace("%displayname%", zone.displayname)
                        .replace("%reset_time%", String.valueOf(zone.currentResetTimer))
                        .replace("%percent%", String.format("%.1f", pct));
                formatted.add(plugin.getMessageManager().formatColor(replaced));
            }
            td.setText(String.join("\n", formatted));
        }
    }

    private double calculateRemainingPercent(ZoneManager.MineZone zone) {
        return zone.initialBlockCount == 0 ? 0.0 : ((double) zone.remainingBlocks / zone.initialBlockCount) * 100.0;
    }

    private Color parseBackgroundColor(String bg) {
        if (bg.equalsIgnoreCase("ALPHA_ZERO")) return Color.fromARGB(0, 0, 0, 0);
        if (bg.equalsIgnoreCase("RED")) return Color.fromRGB(255, 0, 0);
        if (bg.equalsIgnoreCase("BLUE")) return Color.fromRGB(0, 0, 255);
        if (bg.equalsIgnoreCase("GREEN")) return Color.fromRGB(0, 255, 0);
        return Color.fromARGB(100, 0, 0, 0); // BLACK TRANSLUCENT
    }

    public void removeHologramEntities(String zoneId) {
        UUID textUuid = textDisplayMap.remove(zoneId);
        if (textUuid != null) {
            Entity ent = Bukkit.getEntity(textUuid);
            if (ent != null) ent.remove();
        }
        UUID itemUuid = itemDisplayMap.remove(zoneId);
        if (itemUuid != null) {
            Entity ent = Bukkit.getEntity(itemUuid);
            if (ent != null) ent.remove();
        }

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