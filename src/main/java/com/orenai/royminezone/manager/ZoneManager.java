package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public class ZoneManager {

    public static class MineZone {
        public String id;
        public String displayname;
        public Location pos1, pos2;
        public boolean resetTimeEnabled = true;
        public int resetTimeSeconds = 600;
        public boolean resetPercentEnabled = false;
        public int resetPercentTrigger = 30;
        public Map<Material, Double> spawnBlocks = new HashMap<>();

        public List<String> holoText = new ArrayList<>();
        public boolean textShadow = true;
        public double holoVisibilityDistance = 32.0;
        public double holoScale = 1.2;
        public String holoAlignment = "CENTER";
        public String holoBackground = "ALPHA_ZERO";
        public String holoBillboard = "CENTER";
        public float holoYaw = 0.0f;
        public float holoPitch = 0.0f;
        public double holoOffset = 3.5;

        public Material matHoloMaterial = Material.DIAMOND_ORE;
        public double matHoloScale = 0.8;
        public double matHoloVisibilityDistance = 16.0;
        public String matHoloBillboard = "CENTER";
        public float matHoloYaw = 0.0f;
        public float matHoloPitch = 0.0f;
        public double matHoloOffset = 4.5;

        public int currentResetTimer = 600;
        public int initialBlockCount = 0;
        public int remainingBlocks = 0;
        public final Set<UUID> playersInside = new HashSet<>();
    }

    private final RoyMineZone plugin;
    private final Map<String, MineZone> loadedZones = new HashMap<>();

    public ZoneManager(RoyMineZone plugin) { this.plugin = plugin; }

    public Map<String, MineZone> getLoadedZones() { return loadedZones; }
    public MineZone getZone(String id) { return loadedZones.get(id.toLowerCase()); }

    public void loadZones() {
        loadedZones.clear();
        ConfigurationSection zoneSection = plugin.getConfigManager().getZoneConfig().getConfigurationSection("zones");
        if (zoneSection == null) return;

        for (String key : zoneSection.getKeys(false)) {
            ConfigurationSection zSec = zoneSection.getConfigurationSection(key);
            if (zSec == null) continue;

            MineZone zone = new MineZone();
            zone.id = key.toLowerCase();
            zone.displayname = zSec.getString("displayname", key);

            World world = Bukkit.getWorld(zSec.getString("position.world", "world"));
            if (world != null && zSec.contains("position.pos1")) {
                zone.pos1 = new Location(world, zSec.getInt("position.pos1.x"), zSec.getInt("position.pos1.y"), zSec.getInt("position.pos1.z"));
                zone.pos2 = new Location(world, zSec.getInt("position.pos2.x"), zSec.getInt("position.pos2.y"), zSec.getInt("position.pos2.z"));
            }

            if (zone.pos1 == null || zone.pos2 == null) continue;

            zone.resetTimeEnabled = zSec.getBoolean("reset-time-enabled", true);
            zone.resetTimeSeconds = zSec.getInt("reset-time", 600);
            zone.resetPercentEnabled = zSec.getBoolean("reset-percent-enabled", false);
            zone.resetPercentTrigger = zSec.getInt("reset-percent", 30);

            zone.holoText = zSec.getStringList("holo.text");
            zone.textShadow = zSec.getBoolean("holo.text-shadow", true);
            zone.holoVisibilityDistance = zSec.getDouble("holo.visibility-distance", 32.0);
            zone.holoScale = zSec.getDouble("holo.scale", 1.2);
            zone.holoAlignment = zSec.getString("holo.alignment", "CENTER");
            zone.holoBackground = zSec.getString("holo.background", "ALPHA_ZERO");
            zone.holoBillboard = zSec.getString("holo.billboard", "CENTER");
            zone.holoYaw = (float) zSec.getDouble("holo.yaw", 0.0);
            zone.holoPitch = (float) zSec.getDouble("holo.pitch", 0.0);
            zone.holoOffset = zSec.getDouble("holo.offset", 3.5);

            zone.matHoloMaterial = Material.matchMaterial(zSec.getString("mat.material", "DIAMOND_ORE"));
            if (zone.matHoloMaterial == null) zone.matHoloMaterial = Material.DIAMOND_ORE;
            zone.matHoloScale = zSec.getDouble("mat.scale", 0.8);
            zone.matHoloVisibilityDistance = zSec.getDouble("mat.visibility-distance", 16.0);
            zone.matHoloBillboard = zSec.getString("mat.billboard", "CENTER");
            zone.matHoloYaw = (float) zSec.getDouble("mat.yaw", 0.0);
            zone.matHoloPitch = (float) zSec.getDouble("mat.pitch", 0.0);
            zone.matHoloOffset = zSec.getDouble("mat.offset", 4.5);

            zone.currentResetTimer = zone.resetTimeSeconds;

            ConfigurationSection bSec = zSec.getConfigurationSection("blocks");
            if (bSec != null) {
                for (String matKey : bSec.getKeys(false)) {
                    Material mat = Material.matchMaterial(matKey);
                    if (mat != null) zone.spawnBlocks.put(mat, bSec.getDouble(matKey));
                }
            }

            zone.initialBlockCount = calculateTotalVolume(zone.pos1, zone.pos2);
            zone.remainingBlocks = zone.initialBlockCount;
            loadedZones.put(zone.id, zone);

            Material defMat = Material.matchMaterial(plugin.getConfigManager().getConfig().getString("default-block", "MINECRAFT:STONE"));
            plugin.getFaweManager().fillZoneBlocks(zone.pos1, zone.pos2, zone.spawnBlocks, defMat == null ? Material.STONE : defMat, () -> {
                plugin.getHologramManager().spawnHologramEntities(zone);
            });
        }
    }

    public void saveZones() {
        ConfigurationSection zoneSection = plugin.getConfigManager().getZoneConfig().createSection("zones");

        for (MineZone zone : loadedZones.values()) {
            ConfigurationSection zSec = zoneSection.createSection(zone.id);
            zSec.set("displayname", zone.displayname);
            zSec.set("reset-time-enabled", zone.resetTimeEnabled);
            zSec.set("reset-time", zone.resetTimeSeconds);
            zSec.set("reset-percent-enabled", zone.resetPercentEnabled);
            zSec.set("reset-percent", zone.resetPercentTrigger);
            zSec.set("holo.text", zone.holoText);
            zSec.set("holo.text-shadow", zone.textShadow);
            zSec.set("holo.visibility-distance", zone.holoVisibilityDistance);
            zSec.set("holo.scale", zone.holoScale);
            zSec.set("holo.alignment", zone.holoAlignment);
            zSec.set("holo.background", zone.holoBackground);
            zSec.set("holo.billboard", zone.holoBillboard);
            zSec.set("holo.yaw", zone.holoYaw);
            zSec.set("holo.pitch", zone.holoPitch);
            zSec.set("holo.offset", zone.holoOffset);
            zSec.set("mat.material", zone.matHoloMaterial.name());
            zSec.set("mat.scale", zone.matHoloScale);
            zSec.set("mat.visibility-distance", zone.matHoloVisibilityDistance);
            zSec.set("mat.billboard", zone.matHoloBillboard);
            zSec.set("mat.yaw", zone.matHoloYaw);
            zSec.set("mat.pitch", zone.matHoloPitch);
            zSec.set("mat.offset", zone.matHoloOffset);

            ConfigurationSection bSec = zSec.createSection("blocks");
            for (Map.Entry<Material, Double> entry : zone.spawnBlocks.entrySet()) {
                bSec.set(entry.getKey().name(), entry.getValue());
            }

            zSec.set("position.world", zone.pos1.getWorld().getName());
            zSec.set("position.pos1.x", zone.pos1.getBlockX());
            zSec.set("position.pos1.y", zone.pos1.getBlockY());
            zSec.set("position.pos1.z", zone.pos1.getBlockZ());
            zSec.set("position.pos2.x", zone.pos2.getBlockX());
            zSec.set("position.pos2.y", zone.pos2.getBlockY());
            zSec.set("position.pos2.z", zone.pos2.getBlockZ());
        }
        plugin.getConfigManager().saveZoneFile();
    }

    public void createZone(String id, Location p1, Location p2) {
        MineZone zone = new MineZone();
        zone.id = id.toLowerCase();
        zone.displayname = id;
        zone.pos1 = p1;
        zone.pos2 = p2;
        zone.initialBlockCount = calculateTotalVolume(p1, p2);
        zone.remainingBlocks = zone.initialBlockCount;

        List<String> defaultLines = plugin.getConfigManager().getConfig().getStringList("default-hologram.text");
        zone.holoText.addAll(defaultLines);

        loadedZones.put(zone.id, zone);

        Material defMat = Material.matchMaterial(plugin.getConfigManager().getConfig().getString("default-block", "MINECRAFT:STONE"));
        plugin.getFaweManager().fillZoneBlocks(p1, p2, zone.spawnBlocks, defMat == null ? Material.STONE : defMat, () -> {
            plugin.getHologramManager().spawnHologramEntities(zone);
            saveZones();
        });
    }

    public void removeZone(String id) {
        MineZone zone = getZone(id);
        if (zone == null) return;

        plugin.getHologramManager().removeHologramEntities(zone.id);
        // SỬA LỖI: Đã loại bỏ dòng lệnh tham chiếu WorldGuard lỗi tại đây
        clearBlocksToAir(zone);

        loadedZones.remove(zone.id);
        saveZones();
    }

    public void clearBlocksToAir(MineZone zone) {
        plugin.getFaweManager().fillZoneBlocks(zone.pos1, zone.pos2, new HashMap<>(), Material.AIR, () -> {});
    }

    public int calculateTotalVolume(Location p1, Location p2) {
        return (Math.abs(p1.getBlockX() - p2.getBlockX()) + 1) *
                (Math.abs(p1.getBlockY() - p2.getBlockY()) + 1) *
                (Math.abs(p1.getBlockZ() - p2.getBlockZ()) + 1);
    }

    public Location getHighestCenterLocation(Location p1, Location p2) {
        double minX = Math.min(p1.getX(), p2.getX());
        double maxX = Math.max(p1.getX(), p2.getX());
        double minZ = Math.min(p1.getZ(), p2.getZ());
        double maxZ = Math.max(p1.getZ(), p2.getZ());
        double maxY = Math.max(p1.getY(), p2.getY());
        return new Location(p1.getWorld(), minX + (maxX - minX) / 2.0 + 0.5, maxY + 1.0, minZ + (maxZ - minZ) / 2.0 + 0.5);
    }

    public void safeTeleportPlayersUpward(MineZone zone) {
        double maxY = Math.max(zone.pos1.getY(), zone.pos2.getY()) + 1.5;
        Location center = getHighestCenterLocation(zone.pos1, zone.pos2);
        center.setY(maxY);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getWorld().equals(zone.pos1.getWorld()) && isInside(p.getLocation(), zone.pos1, zone.pos2)) {
                p.teleport(center);
            }
        }
    }

    public boolean isInside(Location loc, Location p1, Location p2) {
        double minX = Math.min(p1.getX(), p2.getX());
        double maxX = Math.max(p1.getX(), p2.getX());
        double minY = Math.min(p1.getY(), p2.getY());
        double maxY = Math.max(p1.getY(), p2.getY());
        double minZ = Math.min(p1.getZ(), p2.getZ());
        double maxZ = Math.max(p1.getZ(), p2.getZ());
        return loc.getX() >= minX && loc.getX() <= maxX &&
                loc.getY() >= minY && loc.getY() <= maxY &&
                loc.getZ() >= minZ && loc.getZ() <= maxZ;
    }
}