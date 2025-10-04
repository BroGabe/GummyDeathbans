package com.candyrealms.gummydeathbans.configuration;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {

    private final GummyDeathbans plugin;

    private FileConfiguration config;

    @Getter
    private String title;

    @Getter
    private String subtitleLives;

    @Getter
    private String subtitle;

    @Getter
    private String worldName;

    @Getter
    private String unbanTitle;

    @Getter
    private String unbanSubTitle;

    @Getter
    private int banTime;

    @Getter
    private int maxLives;

    @Getter
    private int allowedRadius;

    @Getter
    private Location spawnLocation;

    @Getter
    private Location kothLocation;

    @Getter
    private Location kothSpawn;

    public ConfigManager(GummyDeathbans plugin) {
        this.plugin = plugin;

        config = plugin.getConfig();

        cacheValues();
    }

    private void cacheValues() {
        title = config.getString("messages.death-title");
        subtitleLives = config.getString("messages.death-subtitle-lives");
        subtitle = config.getString("messages.death-subtitle");
        unbanTitle = config.getString("messages.unban-title");
        unbanSubTitle = config.getString("messages.unban-subtitle");
        worldName = config.getString("settings.world-name");
        banTime = config.getInt("settings.ban-time");
        allowedRadius = config.getInt("settings.allowed-radius");
        maxLives = config.getInt("settings.max-lives");
        setupLocations();
    }

    private void setupLocations() {
        setupSpawnLocation();
        setupKothLocation();
        setupKothSpawnLocation();
    }

    public void reload() {
        config = plugin.getConfig();

        cacheValues();
    }

    private void setupSpawnLocation() {
        String[] locString = config.getString("settings.spawn-location").split(":");

        String world = locString[0];
        double x = Double.parseDouble(locString[1]);
        double y = Double.parseDouble(locString[2]);
        double z = Double.parseDouble(locString[3]);
        float yaw = Float.parseFloat(locString[4]);
        float pitch = Float.parseFloat(locString[5]);

        spawnLocation = new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
    }

    private void setupKothLocation() {
        String[] locString = config.getString("settings.koth-location").split(":");

        String world = locString[0];
        double x = Double.parseDouble(locString[1]);
        double y = Double.parseDouble(locString[2]);
        double z = Double.parseDouble(locString[3]);
        float yaw = Float.parseFloat(locString[4]);
        float pitch = Float.parseFloat(locString[5]);

        kothLocation = new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
    }

    private void setupKothSpawnLocation() {
        String[] locString = config.getString("settings.koth-spawn").split(":");

        String world = locString[0];
        double x = Double.parseDouble(locString[1]);
        double y = Double.parseDouble(locString[2]);
        double z = Double.parseDouble(locString[3]);
        float yaw = Float.parseFloat(locString[4]);
        float pitch = Float.parseFloat(locString[5]);

        kothSpawn = new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
    }
}
