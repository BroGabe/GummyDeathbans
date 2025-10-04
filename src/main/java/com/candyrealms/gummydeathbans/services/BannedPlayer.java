package com.candyrealms.gummydeathbans.services;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import com.candyrealms.gummydeathbans.configuration.ConfigManager;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

public class BannedPlayer {

    @Getter
    private final UUID playerUUID;

    @Getter
    private Instant bannedTime;

    @Getter
    private int livesLeft;

    public BannedPlayer(GummyDeathbans plugin, UUID playerUUID) {
        this.playerUUID = playerUUID;

        ConfigManager configManager = plugin.getConfigManager();

        livesLeft = configManager.getMaxLives() -1;
    }

    public boolean isBanned() {
        if(bannedTime == null) return false;

        return bannedTime.isAfter(Instant.now());
    }

    public boolean hasBan() {
        return (bannedTime != null);
    }

    public void setLivesLeft(int newLives) {
        livesLeft = Math.max(0, newLives);
    }

    public void addBanTimer(int seconds) {
        bannedTime = Instant.now().plusSeconds(seconds);
    }

}
