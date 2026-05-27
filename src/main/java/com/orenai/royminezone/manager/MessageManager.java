package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageManager {

    private final RoyMineZone plugin;
    private File messageFile;
    private FileConfiguration messageConfig;
    private final Pattern hexPattern = Pattern.compile("&#([A-Fa-f0-9]{6})");

    public MessageManager(RoyMineZone plugin) {
        this.plugin = plugin;
        initFile();
    }

    private void initFile() {
        messageFile = new File(plugin.getDataFolder(), "message.yml");
        if (!messageFile.exists()) {
            plugin.saveResource("message.yml", false);
        }
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
    }

    public void reload() {
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
    }

    public String getMessage(String path) {
        String msg = messageConfig.getString(path, "");
        if (msg.isEmpty() && !path.equals("prefix")) return "§cMissing key: " + path;
        String prefix = messageConfig.getString("prefix", "");
        return formatColor(prefix + msg);
    }

    public String getRawMessage(String path) {
        return formatColor(messageConfig.getString(path, ""));
    }

    public String formatColor(String message) {
        if (message == null) return "";
        Matcher matcher = hexPattern.matcher(message);
        StringBuilder buffer = new StringBuilder();
        while (matcher.find()) {
            String color = matcher.group(1);
            StringBuilder hexColor = new StringBuilder("§x");
            for (char ch : color.toCharArray()) {
                hexColor.append('§').append(ch);
            }
            matcher.appendReplacement(buffer, hexColor.toString());
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}