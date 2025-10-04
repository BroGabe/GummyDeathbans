package com.candyrealms.gummydeathbans.listeners;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import com.candyrealms.gummydeathbans.configuration.ConfigManager;
import com.candyrealms.gummydeathbans.modules.types.BanModule;
import com.golfing8.kore.event.KothPreCapEvent;
import com.golfing8.kore.event.roam.PlayerRoamEnterEvent;
import com.golfing8.kore.event.roam.PlayerRoamWarmupEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PlayerListener implements Listener {

    private final GummyDeathbans plugin;

    private final ConfigManager configManager;

    public PlayerListener(GummyDeathbans plugin) {
        this.plugin = plugin;

        configManager = plugin.getConfigManager();
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        BanModule module = plugin.getModuleManager().getBanModule();

        if(!module.isQueuedBan(event.getPlayer().getUniqueId())) return;

        event.setRespawnLocation(configManager.getKothLocation());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if(!player.getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        event.setKeepInventory(true);
    }

    @EventHandler
    public void onDamageDeath(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        if(!player.getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        if(player.getHealth() - event.getFinalDamage() > 0) return;

        BanModule module = plugin.getModuleManager().getBanModule();

        module.deathPlayer(player.getUniqueId());

        player.setGameMode(GameMode.SPECTATOR);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.playSound(player.getLocation(), Sound.ENDERDRAGON_GROWL, 6, 6);

        player.setHealth(player.getMaxHealth());

        event.setCancelled(true);

        if(module.isBanned(player.getUniqueId())) return;

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if(player == null || !player.isOnline()) return;

            player.setGameMode(GameMode.SURVIVAL);
            plugin.getCombatTagPlus().getTagManager().untag(player.getUniqueId());
            player.teleport(configManager.getKothSpawn());
            player.playSound(player.getLocation(), Sound.ORB_PICKUP, 6, 6);
        }, 60L);
    }

    @EventHandler
    public void onDamageWhenBanned(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player) || !(event.getDamager() instanceof Player)) return;

        Player attacker = (Player) event.getDamager();

        if(!attacker.getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        BanModule module = plugin.getModuleManager().getBanModule();

        if(!module.isBanned(attacker.getUniqueId())) return;

        event.setCancelled(true);

        attacker.setGameMode(GameMode.SPECTATOR);
        attacker.setAllowFlight(true);
        attacker.setFlying(true);
    }

    @EventHandler
    public void onTryCapture(KothPreCapEvent event) {
        if(event.getPlayer().isOp()) return;

        Player player = event.getPlayer();

        if(!player.getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        if(player.getGameMode() != GameMode.SPECTATOR) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onMoveFar(PlayerMoveEvent event) {
        if(event.getPlayer().isOp()) return;

        if(!event.getPlayer().getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        if(!configManager.getKothLocation().getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        if(event.getPlayer().getGameMode() != GameMode.SPECTATOR) return;

        Block initialBlock = event.getFrom().clone().subtract(0, 1, 0).getBlock();
        Block toBlock = event.getTo().clone().subtract(0, 1, 0).getBlock();

        if(initialBlock.equals(toBlock)) return;

        Player player = event.getPlayer();

        if(player.getLocation().distance(configManager.getKothLocation()) < configManager.getAllowedRadius()) return;

        player.teleport(configManager.getKothLocation());
        player.playSound(player.getLocation(), Sound.NOTE_BASS, 6, 6);
    }

    @EventHandler
    public void onRoam(PlayerRoamWarmupEvent event) {
        if(!event.getPlayer().getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        BanModule module = plugin.getModuleManager().getBanModule();

        if(!module.isBanned(event.getPlayer().getUniqueId())) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onRoamEnter(PlayerRoamEnterEvent event) {
        if(!event.getPlayer().getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        BanModule module = plugin.getModuleManager().getBanModule();

        if(!module.isBanned(event.getPlayer().getUniqueId())) return;

        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onTeleport(PlayerTeleportEvent event) {
        if(event.isCancelled()) return;

        if(event.getFrom().getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;
        if(!event.getTo().getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

        BanModule module = plugin.getModuleManager().getBanModule();

        if(!module.isBanned(event.getPlayer().getUniqueId())) return;

        Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if(player == null || !player.isOnline()) return;
            if(!player.getWorld().getName().equalsIgnoreCase(configManager.getWorldName())) return;

            player.setGameMode(GameMode.SPECTATOR);
            player.setAllowFlight(true);
            player.setFlying(true);
            player.playSound(player.getLocation(), Sound.ANVIL_LAND, 6, 6);

        }, 60L);
    }

}
