package dev.lumenmp.lobby;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.lobby.command.PlayerCommands;
import dev.lumenmp.lobby.listener.PlayerListener;
import dev.lumenmp.lobby.sidebar.LobbySidebar;
import dev.lumenmp.paper.LumenEngine;
import org.bukkit.Location;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import static dev.kurai.i18n4j.TranslationKey.translationKey;

public final class LobbyPlugin extends JavaPlugin {

    public static final TranslationKey BASE_KEY = translationKey("lobby");

    private LumenEngine engine;

    private Location spawnLocation;

    @Override
    public void onEnable() {
        this.engine = this.getServer().getServicesManager().load(LumenEngine.class);
        if (this.engine == null) {
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.saveDefaultConfig();
        this.spawnLocation = Location.deserialize(
                this.getConfig().getConfigurationSection("spawn").getValues(false));

        final var lamp = this.engine.lampBuilder(this).build();
        lamp.register(new PlayerCommands(this));

        final LobbySidebar sidebar = new LobbySidebar(this);
        sidebar.start();

        final PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(new PlayerListener(this, sidebar), this);
    }

    public LumenEngine engine() {
        return this.engine;
    }

    public Location spawnLocation() {
        return this.spawnLocation;
    }
}
