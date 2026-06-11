package com.padawan.radiuspickaxe;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class RadiusPickaxePlugin extends JavaPlugin {

    private NamespacedKey pickaxeKey;

    @Override
    public void onEnable() {
        pickaxeKey = new NamespacedKey(this, "radius_pickaxe");

        getCommand("radiuspickaxe").setExecutor(new GiveCommand(this));
        getServer().getPluginManager().registerEvents(new PickaxeListener(this), this);
    }

    public NamespacedKey getPickaxeKey() {
        return pickaxeKey;
    }
}
