package dev.lumenmp.lobby.command;

import dev.lumenmp.lobby.LobbyPlugin;
import dev.lumenmp.paper.player.LumenPlayer;
import revxrsal.commands.annotation.Command;

public final class PlayerCommands {

    private final LobbyPlugin plugin;

    public PlayerCommands(final LobbyPlugin plugin) {
        this.plugin = plugin;
    }

    @Command("spawn")
    public void spawn(final LumenPlayer player) {
        player.player().teleport(this.plugin.spawnLocation());
    }
}
