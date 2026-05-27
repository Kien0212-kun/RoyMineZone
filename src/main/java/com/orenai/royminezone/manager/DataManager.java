package com.orenai.royminezone.manager;

import com.orenai.royminezone.RoyMineZone;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataManager {

    public enum ChatState {
        NONE, EDIT_DISPLAYNAME, EDIT_TIMER, EDIT_PERCENT, ADD_BLOCK_RATE,
        EDIT_TEXT_RAW, EDIT_TEXT_DISTANCE, EDIT_TEXT_SCALE, EDIT_TEXT_OFFSET,
        EDIT_MAT_TYPE, EDIT_MAT_SCALE, EDIT_MAT_DISTANCE, EDIT_MAT_OFFSET
    }

    public static class PlayerSession {
        public Location pos1;
        public Location pos2;
        public ChatState chatState = ChatState.NONE;
        public String targetZoneId;
        public Object contextData;
    }

    private final RoyMineZone plugin;
    private final Map<UUID, PlayerSession> sessions = new HashMap<>();

    public DataManager(RoyMineZone plugin) { this.plugin = plugin; }

    public PlayerSession getSession(Player player) {
        return sessions.computeIfAbsent(player.getUniqueId(), k -> new PlayerSession());
    }

    public void clearSession(Player player) { sessions.remove(player.getUniqueId()); }
}