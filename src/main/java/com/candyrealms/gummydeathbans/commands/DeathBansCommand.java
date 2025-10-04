package com.candyrealms.gummydeathbans.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import com.candyrealms.gummydeathbans.GummyDeathbans;
import com.candyrealms.gummydeathbans.configuration.ConfigManager;
import com.candyrealms.gummydeathbans.modules.types.BanModule;
import com.candyrealms.gummydeathbans.utils.ColorUtil;
import org.bukkit.command.CommandSender;

@CommandAlias("deathbans|gdb|cdb|deathban|db")
public class DeathBansCommand extends BaseCommand {

    private final GummyDeathbans plugin;

    private final ConfigManager configManager;

    public DeathBansCommand(GummyDeathbans plugin) {
        this.plugin = plugin;

        configManager = plugin.getConfigManager();
    }

    @Subcommand("unban")
    @Syntax("<player>")
    @CommandPermission("candycore.admin")
    @CommandCompletion("@players")
    public void onUnban(CommandSender sender, OnlinePlayer player) {
        BanModule module = plugin.getModuleManager().getBanModule();

        if(!module.isBanned(player.getPlayer().getUniqueId())) {
            sender.sendMessage(ColorUtil.color("&4&lBANS &fThis user is not banned!"));
            return;
        }

        module.unbanPlayer(player.getPlayer().getUniqueId(), true);

        sender.sendMessage(ColorUtil.color("&4&lBANS &fYou have unbanned this player."));
    }

    @Subcommand("ban")
    @Syntax("<player>")
    @CommandPermission("candycore.admin")
    @CommandCompletion("@players")
    public void onBan(CommandSender sender, OnlinePlayer player) {
        BanModule module = plugin.getModuleManager().getBanModule();

        if(module.isBanned(player.getPlayer().getUniqueId())) {
            sender.sendMessage(ColorUtil.color("&4&lBANS &fThis user is already banned!"));
            return;
        }

        module.banPlayer(player.getPlayer().getUniqueId());

        sender.sendMessage(ColorUtil.color("&4&lBANS &fYou have banned this player."));
    }

    @Subcommand("addlife")
    @Syntax("<player>")
    @CommandPermission("candycore.admin")
    @CommandCompletion("@players")
    public void onAddLife(CommandSender sender, OnlinePlayer player) {
        BanModule module = plugin.getModuleManager().getBanModule();
        module.addLife(player.getPlayer().getUniqueId());

        sender.sendMessage(ColorUtil.color("&4&lBANS &fYou have added a life to this player."));
    }

    @Default
    @Subcommand("help")
    @CommandPermission("candycore.admin")
    public void onHelp(CommandSender sender) {
        sender.sendMessage(" ");
        sender.sendMessage(ColorUtil.color("&6&lDeathbans &e&lCommands &e-"));
        sender.sendMessage(" ");
        sender.sendMessage(ColorUtil.color("&e- /db unban"));
        sender.sendMessage(ColorUtil.color("&e- /db ban"));
        sender.sendMessage(ColorUtil.color("&e- /db addlife"));
        sender.sendMessage(" ");
    }
}
