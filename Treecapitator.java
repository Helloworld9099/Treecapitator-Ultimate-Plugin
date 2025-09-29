package treecapitator;

import org.bukkit.plugin.java.JavaPlugin;
import treecapitator.listeners.PlayerListener;

public class Treecapitator extends JavaPlugin {

    private static Treecapitator instance;
    
    @Override
public void onEnable() {
    instance = this;
    saveDefaultConfig();
    getLogger().info("Treecapitator enabled! About to create listener...");

    try {
        PlayerListener listener = new PlayerListener(this);
        getLogger().info("PlayerListener constructor ran successfully!");
        getServer().getPluginManager().registerEvents(listener, this);
        getLogger().info("Listener registered successfully!");
    } catch (Exception e) {
        getLogger().severe("Failed to register listener!");
        e.printStackTrace();
    }

    getLogger().info("Treecapitator fully enabled!");
}


    @Override
    public void onDisable() {
        getLogger().info("Treecapitator has been disabled!");
    }
    
    public static Treecapitator getInstance() {
        return instance;
    }
}