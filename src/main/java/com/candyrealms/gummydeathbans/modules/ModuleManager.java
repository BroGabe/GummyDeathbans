package com.candyrealms.gummydeathbans.modules;

import com.candyrealms.gummydeathbans.GummyDeathbans;
import com.candyrealms.gummydeathbans.modules.types.BanModule;
import lombok.Getter;

@Getter
public class ModuleManager {

    private final BanModule banModule;

    public ModuleManager(GummyDeathbans plugin) {
        banModule = new BanModule(plugin);
    }
}
