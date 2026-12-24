package dev.lumenmp.lobby.listener;

import dev.lumenmp.lobby.LobbyPlugin;
import dev.lumenmp.lobby.sidebar.LobbySidebar;
import io.papermc.paper.event.player.PlayerClientLoadedWorldEvent;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.meta.FireworkMeta;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PlayerListener implements Listener {

    private final LobbyPlugin plugin;
    private final LobbySidebar sidebar;

    private final Set<UUID> joiningPlayers = new HashSet<>();

    public PlayerListener(final LobbyPlugin plugin, final LobbySidebar sidebar) {
        this.plugin = plugin;
        this.sidebar = sidebar;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        this.joiningPlayers.add(player.getUniqueId());
        player.teleport(this.plugin.spawnLocation());
        this.sidebar.show(player);
    }

    @EventHandler
    public void onClientLoaded(final PlayerClientLoadedWorldEvent event) {
        final Player player = event.getPlayer();
        if (!this.joiningPlayers.remove(player.getUniqueId())) {
            return;
        }

        this.plugin.getServer().getScheduler().runTaskAsynchronously(this.plugin, () -> {
            if (this.hasActiveRank(player.getUniqueId())) {
                player.getScheduler().run(this.plugin, _ -> this.launchFirework(player), null);
            }
        });
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        this.joiningPlayers.remove(event.getPlayer().getUniqueId());
    }

    private boolean hasActiveRank(final UUID owner) {
        return !this.plugin
                .engine()
                .client()
                .rankService()
                .findActiveRanksByOwner(owner)
                .isEmpty();
    }

    private void launchFirework(final Player player) {
        player.getWorld().spawn(player.getLocation().clone().add(0, 2, 0), Firework.class, firework -> {
            final FireworkMeta meta = firework.getFireworkMeta();
            meta.addEffect(FireworkEffect.builder()
                    .with(FireworkEffect.Type.BALL_LARGE)
                    .withColor(Color.ORANGE)
                    .withFade(Color.YELLOW)
                    .build());
            firework.setFireworkMeta(meta);
            firework.detonate();
        });
    }
}
