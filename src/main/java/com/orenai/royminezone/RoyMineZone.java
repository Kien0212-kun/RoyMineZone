package com.orenai.royminezone;

import com.orenai.royminezone.command.MineCommand;
import com.orenai.royminezone.listener.BlockListener;
import com.orenai.royminezone.listener.ChatInputListener;
import com.orenai.royminezone.listener.PlayerListener;
import com.orenai.royminezone.manager.*;
import org.bukkit.plugin.java.JavaPlugin;

public final class RoyMineZone extends JavaPlugin {

    private static RoyMineZone instance;
    private ConfigManager configManager;
    private MessageManager messageManager;
    private FAWEManager faweManager;
    private ZoneManager zoneManager;
    private HologramManager hologramManager;
    private ResetManager resetManager;
    private DataManager dataManager;
    private FarmlandManager farmlandManager;

    @Override
    public void onEnable() {
        instance = this;

        this.configManager = new ConfigManager(this);
        this.messageManager = new MessageManager(this);
        this.dataManager = new DataManager(this);
        this.faweManager = new FAWEManager(this);
        this.hologramManager = new HologramManager(this);
        this.zoneManager = new ZoneManager(this);
        this.resetManager = new ResetManager(this);
        this.farmlandManager = new FarmlandManager(this);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);

        MineCommand mineCommand = new MineCommand(this);
        getCommand("rmz").setExecutor(mineCommand);
        getCommand("rmz").setTabCompleter(mineCommand);

        this.zoneManager.loadZones();
        this.resetManager.startTasks();

        getLogger().info("RoyMineZone đã kích hoạt thành công!");
    }

    @Override
    public void onDisable() {
        if (this.resetManager != null) this.resetManager.stopTasks();
        if (this.farmlandManager != null) this.farmlandManager.cleanup();

        if (this.zoneManager != null && this.hologramManager != null) {
            for (ZoneManager.MineZone zone : this.zoneManager.getLoadedZones().values()) {
                this.hologramManager.removeHologramEntities(zone.id);
                this.zoneManager.clearBlocksToAir(zone);
            }
            this.zoneManager.saveZones();
        }
    }

    public static RoyMineZone getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public MessageManager getMessageManager() { return messageManager; }
    public FAWEManager getFaweManager() { return faweManager; }
    public ZoneManager getZoneManager() { return zoneManager; }
    public HologramManager getHologramManager() { return hologramManager; }
    public ResetManager getResetManager() { return resetManager; }
    public DataManager getDataManager() { return dataManager; }
    public FarmlandManager getFarmlandManager() { return farmlandManager; }
}