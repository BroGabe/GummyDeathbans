package com.candyrealms.gummydeathbans.placeholders;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class BanPlaceholders extends PlaceholderExpansion {

    private final GummyDeathbans plugin;

    public BanPlaceholders(GummyDeathbans plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "candydeathbans";
    }

    @Override
    public @NotNull String getAuthor() {
        return "CandyRealms";
    }

    @Override
    public @NotNull String getVersion() {
        return "";
    }

    @Override
    public boolean persist() {
        return true; //
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (params.equalsIgnoreCase("lives")) {
            return String.valueOf(plugin.getModuleManager().getBanModule().getPlayerLives(player.getUniqueId()));
        }

        if (params.equalsIgnoreCase("timeleft")) {
            return plugin.getModuleManager().getBanModule().getCooldownString(player.getPlayer()); //
        }

        return null; //
    }
}
