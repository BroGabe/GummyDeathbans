package com.candyrealms.gummydeathbans;

import co.aikar.commands.PaperCommandManager;
import com.candyrealms.gummydeathbans.commands.DeathBansCommand;
import com.candyrealms.gummydeathbans.configuration.ConfigManager;
import com.candyrealms.gummydeathbans.listeners.PlayerListener;
import com.candyrealms.gummydeathbans.modules.ModuleManager;
import com.candyrealms.gummydeathbans.placeholders.BanPlaceholders;
import lombok.Getter;
import net.minelink.ctplus.CombatTagPlus;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class GummyDeathbans extends JavaPlugin {

    @Getter
    private ConfigManager configManager;

    @Getter
    private ModuleManager moduleManager;

    @Getter
    private CombatTagPlus combatTagPlus;

    @Override
    public void onEnable() {
        // Plugin startup logic
        saveDefaultConfig();
        registerCombatTag();
        configManager = new ConfigManager(this);

        moduleManager = new ModuleManager(this);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) { //
            new BanPlaceholders(this).register();
        }

        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);

        PaperCommandManager manager = new PaperCommandManager(this);
        manager.registerCommand(new DeathBansCommand(this));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private void registerCombatTag() {
        if(Bukkit.getPluginManager().getPlugin("CombatTagPlus") == null) return;

        combatTagPlus = (CombatTagPlus) Bukkit.getPluginManager().getPlugin("CombatTagPlus");
        System.out.println("[GummyDeathBans] Loading CombatTagPlus Support");
    }
}
