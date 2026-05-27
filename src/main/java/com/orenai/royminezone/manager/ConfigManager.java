package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class ConfigManager {

    private final RoyMineZone plugin;
    private File configFile, menuFile, zoneFile, dataFile;
    private FileConfiguration config, menu, zone, data;

    public ConfigManager(RoyMineZone plugin) {
        this.plugin = plugin;
        createFiles();
    }

    private void createFiles() {
        configFile = new File(plugin.getDataFolder(), "config.yml");
        menuFile = new File(plugin.getDataFolder(), "menu.yml");
        zoneFile = new File(plugin.getDataFolder(), "zone.yml");
        dataFile = new File(plugin.getDataFolder(), "data.yml");

        if (!configFile.exists()) plugin.saveResource("config.yml", false);
        if (!menuFile.exists()) plugin.saveResource("menu.yml", false);
        if (!zoneFile.exists()) plugin.saveResource("zone.yml", false);
        if (!dataFile.exists()) plugin.saveResource("data.yml", false);

        reloadAll();
    }

    public void reloadAll() {
        config = YamlConfiguration.loadConfiguration(configFile);
        menu = YamlConfiguration.loadConfiguration(menuFile);
        zone = YamlConfiguration.loadConfiguration(zoneFile);
        data = YamlConfiguration.loadConfiguration(dataFile);
    }

    public void saveZoneFile() {
        try { zone.save(zoneFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public void saveDataFile() {
        try { data.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public FileConfiguration getConfig() { return config; }
    public FileConfiguration getMenuConfig() { return menu; }
    public FileConfiguration getZoneConfig() { return zone; }
    public FileConfiguration getDataConfig() { return data; }
}