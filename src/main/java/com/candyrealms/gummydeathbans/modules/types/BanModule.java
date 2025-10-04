package com.candyrealms.gummydeathbans.modules.types;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import com.candyrealms.gummydeathbans.configuration.ConfigManager;
import com.candyrealms.gummydeathbans.services.BannedPlayer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

public class BanModule {

    private final GummyDeathbans plugin;

    private final MessageModule messageModule;

    private BukkitTask unbanTask;

    private final Map<UUID, BannedPlayer> bannedPlayers = new HashMap<>();

    private final Set<UUID> queuedBans = new HashSet<>();

    public BanModule(GummyDeathbans plugin) {
        this.plugin = plugin;

        messageModule = new MessageModule(plugin, this);
    }

    public void deathPlayer(UUID playerUUID) {
        if(isBanned(playerUUID)) return;

        if(!bannedPlayers.containsKey(playerUUID)) {
            bannedPlayers.put(playerUUID, new BannedPlayer(plugin, playerUUID));
            messageModule.sendDeathTitle(playerUUID);
            return;
        }

        ConfigManager configManager = plugin.getConfigManager();

        BannedPlayer bannedPlayer = bannedPlayers.get(playerUUID);

        bannedPlayer.setLivesLeft(getPlayerLives(playerUUID)-1);
        messageModule.sendDeathTitle(playerUUID);

        if(getPlayerLives(playerUUID) > 0) return;

        queuedBans.add(playerUUID);
        bannedPlayer.addBanTimer(configManager.getBanTime());
        startUnbanTask();

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            removeQueuedBan(playerUUID);
        }, 60L);
    }

    public void banPlayer(UUID playerUUID) {
        if(isBanned(playerUUID)) return;
        if(Bukkit.getPlayer(playerUUID) == null || !Bukkit.getPlayer(playerUUID).isOnline()) return;

        Player player = Bukkit.getPlayer(playerUUID);
        BannedPlayer bannedPlayer = bannedPlayers.computeIfAbsent(playerUUID, k-> new BannedPlayer(plugin, k));

        bannedPlayer.setLivesLeft(0);
        bannedPlayer.addBanTimer(plugin.getConfigManager().getBanTime());

        messageModule.sendDeathTitle(playerUUID);

        if(!player.getWorld().getName().equalsIgnoreCase(plugin.getConfigManager().getWorldName())) return;

        player.setGameMode(GameMode.SPECTATOR);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 6, 6);
    }

    public void unbanPlayer(UUID playerUUID, boolean manual) {
        if(!bannedPlayers.containsKey(playerUUID)) return;

        ConfigManager configManager = plugin.getConfigManager();

        if(manual) {
            bannedPlayers.remove(playerUUID);
        }

        if(Bukkit.getPlayer(playerUUID) == null || !Bukkit.getPlayer(playerUUID).isOnline()) return;

        Player player = Bukkit.getPlayer(playerUUID);

        messageModule.sendUnbanTitle(playerUUID);

        if(!player.getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        player.teleport(configManager.getSpawnLocation());
    }

    public String getCooldownString(Player player) {
        if(!bannedPlayers.containsKey(player.getUniqueId())) return "0M 00S";
        if(!bannedPlayers.get(player.getUniqueId()).hasBan()) return "0M 00S";

        Duration duration = Duration.between(Instant.now(), bannedPlayers.get(player.getUniqueId()).getBannedTime());

        if (duration.isNegative() || duration.isZero()) {
            return "0M 00S";
        }

        long totalSeconds = duration.getSeconds();
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return String.format("%dM %02dS", minutes, seconds);
    }

    public boolean isQueuedBan(UUID playerUUID) {
        return queuedBans.contains(playerUUID);
    }

    public void removeQueuedBan(UUID playerUUID) {
        queuedBans.remove(playerUUID);
    }

    public boolean isBanned(UUID playerUUID) {
        if(!bannedPlayers.containsKey(playerUUID)) return false;

        return bannedPlayers.get(playerUUID).isBanned();
    }

    private void startUnbanTask() {
        if(isTaskRunning()) return;
        if(bannedPlayers.values().stream().noneMatch(BannedPlayer::hasBan)) return;

        unbanTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            Iterator<Map.Entry<UUID, BannedPlayer>> entryIterator = bannedPlayers.entrySet().iterator();

            while(entryIterator.hasNext()) {
                Map.Entry<UUID, BannedPlayer> entry = entryIterator.next();

                BannedPlayer bannedPlayer = entry.getValue();

                if(bannedPlayer.isBanned()) continue;
                if(!bannedPlayer.hasBan()) continue;

                unbanPlayer(bannedPlayer.getPlayerUUID(), false);

                entryIterator.remove();
            }

            if(bannedPlayers.isEmpty()) {
                unbanTask.cancel();
            }

        }, 200L, 200L);
    }

    public int getPlayerLives(UUID playerUUID) {
        if(!bannedPlayers.containsKey(playerUUID)) return plugin.getConfigManager().getMaxLives();

        return Math.max(0, bannedPlayers.get(playerUUID).getLivesLeft());
    }

    public void addLife(UUID playerUUID) {
        if(!bannedPlayers.containsKey(playerUUID)) return;

        BannedPlayer bannedPlayer = bannedPlayers.get(playerUUID);

        bannedPlayer.setLivesLeft(Math.min(plugin.getConfigManager().getMaxLives(), getPlayerLives(playerUUID) +1));
    }

    private boolean isTaskRunning() {
        if(unbanTask == null) return false;

        return (Bukkit.getScheduler().isCurrentlyRunning(unbanTask.getTaskId()) || Bukkit.getScheduler().isQueued(unbanTask.getTaskId()));
    }
}
