package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FarmlandManager {

    public static class CropConfig {
        public Material material;
        public int fromAge;
        public int toAge;
        public int growIntervalSeconds;
    }

    public static class GrowingCrop {
        public Location location;
        public Material material;
        public int targetAge;
        public int intervalMs;
        public long nextGrowTime;
    }

    public static class FarmlandZone {
        public String id;
        public Location pos1;
        public Location pos2;
        public Map<Location, Material> cropBlocks = new HashMap<>();

        public FarmlandZone(String id, Location pos1, Location pos2) {
            this.id = id;
            this.pos1 = pos1;
            this.pos2 = pos2;
        }
    }

    private final RoyMineZone plugin;
    private final Map<Material, CropConfig> cropConfigs = new HashMap<>();
    private final Map<String, FarmlandZone> farmlandZones = new HashMap<>();
    private final Map<Location, GrowingCrop> growingCrops = new ConcurrentHashMap<>();
    private BukkitTask growthTask;

    private final File farmzoneFile;
    private final YamlConfiguration farmzoneConfig;

    public FarmlandManager(RoyMineZone plugin) {
        this.plugin = plugin;
        this.farmzoneFile = new File(plugin.getDataFolder(), "farmzone.yml");
        if (!farmzoneFile.exists()) {
            try {
                farmzoneFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create farmzone.yml: " + e.getMessage());
            }
        }
        this.farmzoneConfig = YamlConfiguration.loadConfiguration(farmzoneFile);

        loadCropConfigs();
        loadFarmlandZones();
        startGrowthTask();
        scanLoadedCrops();
    }

    public Map<String, FarmlandZone> getFarmlandZones() {
        return farmlandZones;
    }

    public FarmlandZone getFarmlandZone(String id) {
        return farmlandZones.get(id.toLowerCase());
    }

    public void loadCropConfigs() {
        cropConfigs.clear();
        FileConfiguration config = plugin.getConfigManager().getConfig();
        ConfigurationSection section = config.getConfigurationSection("farmland.blocks");
        if (section == null) {
            addDefaultCropConfig(Material.WHEAT, 7, 0, 10);
            addDefaultCropConfig(Material.CARROTS, 7, 0, 10);
            addDefaultCropConfig(Material.POTATOES, 7, 0, 10);
            addDefaultCropConfig(Material.BEETROOTS, 3, 0, 10);
            return;
        }
        for (String key : section.getKeys(false)) {
            Material mat = matchCropMaterial(key);
            if (mat == null) {
                plugin.getLogger().warning("Invalid crop material in config: " + key);
                continue;
            }
            int from = section.getInt(key + ".age.from", 7);
            int to = section.getInt(key + ".age.to", 0);
            int interval = section.getInt(key + ".grow-interval-seconds", 10);

            CropConfig cc = new CropConfig();
            cc.material = mat;
            cc.fromAge = from;
            cc.toAge = to;
            cc.growIntervalSeconds = interval;
            cropConfigs.put(mat, cc);
        }
    }

    private void addDefaultCropConfig(Material mat, int from, int to, int interval) {
        CropConfig cc = new CropConfig();
        cc.material = mat;
        cc.fromAge = from;
        cc.toAge = to;
        cc.growIntervalSeconds = interval;
        cropConfigs.put(mat, cc);
    }

    public Material matchCropMaterial(String name) {
        String upper = name.toUpperCase();
        if (upper.equals("CARROT")) return Material.CARROTS;
        if (upper.equals("POTATO")) return Material.POTATOES;
        if (upper.equals("BEETROOT")) return Material.BEETROOTS;
        Material mat = Material.matchMaterial(upper);
        if (mat == null) {
            mat = Material.matchMaterial(upper + "S");
        }
        return mat;
    }

    public boolean isConfiguredCrop(Material material) {
        return cropConfigs.containsKey(material);
    }

    public CropConfig getCropConfig(Material material) {
        return cropConfigs.get(material);
    }

    public void loadFarmlandZones() {
        farmlandZones.clear();
        ConfigurationSection section = farmzoneConfig.getConfigurationSection("farmlands");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection zSec = section.getConfigurationSection(key);
            if (zSec == null) continue;

            String worldName = zSec.getString("world");
            World world = Bukkit.getWorld(worldName);
            if (world == null) continue;

            Location pos1 = new Location(world, zSec.getInt("pos1.x"), zSec.getInt("pos1.y"), zSec.getInt("pos1.z"));
            Location pos2 = new Location(world, zSec.getInt("pos2.x"), zSec.getInt("pos2.y"), zSec.getInt("pos2.z"));

            FarmlandZone zone = new FarmlandZone(key.toLowerCase(), pos1, pos2);

            List<String> locStrings = zSec.getStringList("crops");
            for (String s : locStrings) {
                String[] parts = s.split(",");
                if (parts.length >= 3) {
                    try {
                        int x = Integer.parseInt(parts[0]);
                        int y = Integer.parseInt(parts[1]);
                        int z = Integer.parseInt(parts[2]);
                        Location loc = new Location(world, x, y, z);
                        Material mat = null;
                        if (parts.length == 4) {
                            mat = Material.matchMaterial(parts[3]);
                        }
                        if (mat == null) {
                            if (world.isChunkLoaded(x >> 4, z >> 4)) {
                                mat = loc.getBlock().getType();
                                if (!isConfiguredCrop(mat)) mat = Material.WHEAT;
                            } else {
                                mat = Material.WHEAT;
                            }
                        }
                        zone.cropBlocks.put(loc, mat);
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            }
            farmlandZones.put(zone.id, zone);
        }
    }

    public void createFarmlandZone(String id, Location pos1, Location pos2, Player creator) {
        String zoneId = id.toLowerCase();
        FarmlandZone zone = new FarmlandZone(zoneId, pos1, pos2);

        int x1 = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int x2 = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int y1 = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int y2 = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int z1 = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int z2 = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        int volume = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
        if (volume > 10000000) {
            creator.sendMessage("§cVùng chọn quá lớn (" + volume + " blocks). Tối đa là 10,000,000 blocks để tránh lag.");
            return;
        }

        World world = pos1.getWorld();
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (isConfiguredCrop(block.getType())) {
                        zone.cropBlocks.put(new Location(world, x, y, z), block.getType());
                    }
                }
            }
        }

        farmlandZones.put(zoneId, zone);
        saveFarmlandZoneToFile(zone);

        creator.sendMessage("§aTạo thành công Farmland Zone §e" + zoneId + " §avới §e" + zone.cropBlocks.size() + " §ahạt giống.");
    }

    public void saveFarmlandZone(String id, Player admin) {
        String zoneId = id.toLowerCase();
        FarmlandZone zone = farmlandZones.get(zoneId);
        if (zone == null) {
            admin.sendMessage("§cKhông tìm thấy Farmland Zone '" + zoneId + "'.");
            return;
        }

        int x1 = Math.min(zone.pos1.getBlockX(), zone.pos2.getBlockX());
        int x2 = Math.max(zone.pos1.getBlockX(), zone.pos2.getBlockX());
        int y1 = Math.min(zone.pos1.getBlockY(), zone.pos2.getBlockY());
        int y2 = Math.max(zone.pos1.getBlockY(), zone.pos2.getBlockY());
        int z1 = Math.min(zone.pos1.getBlockZ(), zone.pos2.getBlockZ());
        int z2 = Math.max(zone.pos1.getBlockZ(), zone.pos2.getBlockZ());

        zone.cropBlocks.clear();
        World world = zone.pos1.getWorld();
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (isConfiguredCrop(block.getType())) {
                        zone.cropBlocks.put(new Location(world, x, y, z), block.getType());
                    }
                }
            }
        }

        saveFarmlandZoneToFile(zone);
        admin.sendMessage("§aĐã lưu lại Farmland Zone §e" + zoneId + "§a. Hiện có §e" + zone.cropBlocks.size() + " §ahạt giống.");
    }

    public void removeFarmlandZone(String id) {
        String zoneId = id.toLowerCase();
        farmlandZones.remove(zoneId);
        farmzoneConfig.set("farmlands." + zoneId, null);

        // Save silently and asynchronously
        String content = farmzoneConfig.saveToString();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try (java.io.FileWriter writer = new java.io.FileWriter(farmzoneFile)) {
                writer.write(content);
            } catch (IOException e) {
                plugin.getLogger().severe("Could not save farmzone.yml: " + e.getMessage());
            }
        });
    }

    private void saveFarmlandZoneToFile(FarmlandZone zone) {
        ConfigurationSection zSec = farmzoneConfig.createSection("farmlands." + zone.id);
        zSec.set("world", zone.pos1.getWorld().getName());

        zSec.set("pos1.x", zone.pos1.getBlockX());
        zSec.set("pos1.y", zone.pos1.getBlockY());
        zSec.set("pos1.z", zone.pos1.getBlockZ());

        zSec.set("pos2.x", zone.pos2.getBlockX());
        zSec.set("pos2.y", zone.pos2.getBlockY());
        zSec.set("pos2.z", zone.pos2.getBlockZ());

        List<String> cropsList = new ArrayList<>();
        for (Map.Entry<Location, Material> entry : zone.cropBlocks.entrySet()) {
            Location loc = entry.getKey();
            cropsList.add(loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ() + "," + entry.getValue().name());
        }
        zSec.set("crops", cropsList);

        // Save silently and asynchronously
        String content = farmzoneConfig.saveToString();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try (java.io.FileWriter writer = new java.io.FileWriter(farmzoneFile)) {
                writer.write(content);
            } catch (IOException e) {
                plugin.getLogger().severe("Could not save farmzone.yml: " + e.getMessage());
            }
        });
    }

    public FarmlandZone getFarmlandZoneAt(Location loc) {
        for (FarmlandZone zone : farmlandZones.values()) {
            if (zone.pos1.getWorld().equals(loc.getWorld())) {
                if (isInside(loc, zone.pos1, zone.pos2)) {
                    return zone;
                }
            }
        }
        return null;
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

    public void handleHarvest(Player player, Block block) {
        Material mat = block.getType();
        CropConfig config = getCropConfig(mat);
        if (config == null) return;

        if (block.getBlockData() instanceof Ageable) {
            Ageable ageable = (Ageable) block.getBlockData();
            if (ageable.getAge() == config.fromAge) {
                // Check if RoyCrimsonBoxCore has a reward for this block type via reflection
                org.bukkit.plugin.Plugin rcb = org.bukkit.Bukkit.getPluginManager().getPlugin("RoyCrimsonBoxCore");
                boolean hasRcbReward = false;
                boolean autoPickup = false;
                if (rcb != null && rcb.isEnabled()) {
                    try {
                        Object rewardManager = rcb.getClass().getMethod("getBlockRewardManager").invoke(rcb);
                        if (rewardManager != null) {
                            Object reward = rewardManager.getClass().getMethod("getReward", Material.class).invoke(rewardManager, mat);
                            hasRcbReward = (reward != null);
                        }
                        autoPickup = (boolean) rcb.getConfig().getBoolean("auto-pickup", true);
                    } catch (Exception ignored) {}
                }

                if (!hasRcbReward) {
                    Collection<ItemStack> drops = block.getDrops(player.getInventory().getItemInMainHand());
                    for (ItemStack drop : drops) {
                        if (drop == null || drop.getType().isAir()) continue;
                        if (autoPickup) {
                            java.util.HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(drop);
                            if (!leftover.isEmpty()) {
                                for (ItemStack remaining : leftover.values()) {
                                    block.getWorld().dropItemNaturally(block.getLocation(), remaining);
                                }
                            }
                        } else {
                            block.getWorld().dropItemNaturally(block.getLocation(), drop);
                        }
                    }
                }

                // Play satisfying effect and sound
                block.getWorld().playEffect(block.getLocation(), org.bukkit.Effect.STEP_SOUND, mat);

                // Set metadata to indicate a successful harvest
                block.setMetadata("rmz_harvested", new org.bukkit.metadata.FixedMetadataValue(plugin, mat));

                // Set to target age or air
                if (config.toAge < 0) {
                    block.setType(Material.AIR);
                } else {
                    ageable.setAge(config.toAge);
                    block.setBlockData(ageable);
                }

                // Start growth tracking
                GrowingCrop gc = new GrowingCrop();
                gc.location = block.getLocation();
                gc.material = mat;
                gc.targetAge = config.fromAge;
                gc.intervalMs = config.growIntervalSeconds * 1000;
                gc.nextGrowTime = System.currentTimeMillis() + gc.intervalMs;

                growingCrops.put(block.getLocation(), gc);
            }
        }
    }

    public void startGrowthTask() {
        this.growthTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            Iterator<Map.Entry<Location, GrowingCrop>> it = growingCrops.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Location, GrowingCrop> entry = it.next();
                Location loc = entry.getKey();
                GrowingCrop gc = entry.getValue();

                // Optimization: skip if chunk is not loaded
                if (!loc.getWorld().isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                    continue;
                }

                if (now >= gc.nextGrowTime) {
                    Block block = loc.getBlock();
                    Material currentType = block.getType();
                    if (currentType == gc.material) {
                        if (block.getBlockData() instanceof Ageable) {
                            Ageable ageable = (Ageable) block.getBlockData();
                            int currentAge = ageable.getAge();
                            if (currentAge < gc.targetAge) {
                                ageable.setAge(currentAge + 1);
                                block.setBlockData(ageable);
                                gc.nextGrowTime = now + gc.intervalMs;
                            } else {
                                it.remove();
                            }
                        } else {
                            it.remove();
                        }
                    } else if (currentType == Material.AIR) {
                        // Grow from AIR back to crop at age 0
                        block.setType(gc.material);
                        if (block.getBlockData() instanceof Ageable) {
                            Ageable ageable = (Ageable) block.getBlockData();
                            ageable.setAge(0);
                            block.setBlockData(ageable);
                            gc.nextGrowTime = now + gc.intervalMs;
                        } else {
                            it.remove();
                        }
                    } else {
                        it.remove();
                    }
                }
            }
        }, 20L, 20L); // every 1 second
    }

    public void cleanup() {
        if (growthTask != null) {
            growthTask.cancel();
        }
        growingCrops.clear();
    }

    public void scanLoadedCrops() {
        for (FarmlandZone zone : farmlandZones.values()) {
            World world = zone.pos1.getWorld();
            for (Location loc : zone.cropBlocks.keySet()) {
                if (world.isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                    checkAndRegisterCrop(loc, zone);
                }
            }
        }
    }

    public void checkAndRegisterCrop(Location loc, FarmlandZone zone) {
        if (growingCrops.containsKey(loc)) return;
        Material mat = zone.cropBlocks.get(loc);
        if (mat == null) return;

        CropConfig config = getCropConfig(mat);
        if (config == null) return;

        Block block = loc.getBlock();
        Material currentType = block.getType();

        if (currentType == Material.AIR) {
            GrowingCrop gc = new GrowingCrop();
            gc.location = loc;
            gc.material = mat;
            gc.targetAge = config.fromAge;
            gc.intervalMs = config.growIntervalSeconds * 1000;
            gc.nextGrowTime = System.currentTimeMillis() + gc.intervalMs;
            growingCrops.put(loc, gc);
        } else if (currentType == mat) {
            if (block.getBlockData() instanceof Ageable) {
                Ageable ageable = (Ageable) block.getBlockData();
                if (ageable.getAge() < config.fromAge) {
                    GrowingCrop gc = new GrowingCrop();
                    gc.location = loc;
                    gc.material = mat;
                    gc.targetAge = config.fromAge;
                    gc.intervalMs = config.growIntervalSeconds * 1000;
                    gc.nextGrowTime = System.currentTimeMillis() + gc.intervalMs;
                    growingCrops.put(loc, gc);
                }
            }
        }
    }

    public void checkCropsInChunk(org.bukkit.Chunk chunk) {
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        World world = chunk.getWorld();

        for (FarmlandZone zone : farmlandZones.values()) {
            if (!zone.pos1.getWorld().equals(world)) continue;

            for (Location loc : zone.cropBlocks.keySet()) {
                if ((loc.getBlockX() >> 4) == chunkX && (loc.getBlockZ() >> 4) == chunkZ) {
                    checkAndRegisterCrop(loc, zone);
                }
            }
        }
    }
}
