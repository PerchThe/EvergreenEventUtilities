package me.evergreen;

import me.evergreen.listeners.DragonKillListener;
import org.bukkit.plugin.java.JavaPlugin;

public class EventUtilities extends JavaPlugin {

    @Override
    public void onEnable() {

        saveDefaultConfig();
        if (!getDataFolder().exists()) getDataFolder().mkdirs();

        getServer().getPluginManager().registerEvents(new DragonKillListener(this), this);

        if (getCommand("removeeggfromtheresourceend") != null) {
            getCommand("removeeggfromtheresourceend").setExecutor(new RemoveEggCommand());
        } else {
            getLogger().severe("Failed to register 'removeeggfromtheresourceend'. Is it in plugin.yml?");
        }

        getLogger().info("EvergreenEventUtilities enabled!");
    }
}