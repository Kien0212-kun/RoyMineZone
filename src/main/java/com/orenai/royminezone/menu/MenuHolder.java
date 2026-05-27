package com.orenai.royminezone.menu;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class MenuHolder implements InventoryHolder {
    private final Inventory inventory;
    private final String menuType;
    private final String targetId;

    public MenuHolder(Inventory inventory, String menuType, String targetId) {
        this.inventory = inventory;
        this.menuType = menuType;
        this.targetId = targetId;
    }

    @Override
    public Inventory getInventory() { return inventory; }
    public String getMenuType() { return menuType; }
    public String getTargetId() { return targetId; }
}