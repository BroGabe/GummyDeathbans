package com.candyrealms.gummydeathbans.modules.types;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import com.candyrealms.gummydeathbans.configuration.ConfigManager;
import com.candyrealms.gummydeathbans.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class MessageModule {

    private final ConfigManager configManager;
    private final BanModule module;

    public MessageModule(GummyDeathbans plugin, BanModule module) {
        configManager = plugin.getConfigManager();
        this.module = module;
    }

    public void sendDeathTitle(UUID playerUUID) {
        Player player = Bukkit.getPlayer(playerUUID);

        String title = ColorUtil.color(configManager.getTitle());
        String subtitle = ColorUtil.color((module.getPlayerLives(playerUUID) <=0 ? configManager.getSubtitle() :
                configManager.getSubtitleLives())
                .replace("%lives%", String.valueOf(module.getPlayerLives(playerUUID))));

        player.sendTitle(title, subtitle);
    }

    public void sendUnbanTitle(UUID playerUUID) {
        Player player = Bukkit.getPlayer(playerUUID);

        String title = configManager.getUnbanTitle();
        String subtitle = configManager.getUnbanSubTitle();

        player.sendTitle(ColorUtil.color(title), ColorUtil.color(subtitle));
    }
}
