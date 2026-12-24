package dev.lumenmp.lobby.sidebar;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.exception.LumenException;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.rank.type.RankType;
import dev.lumenmp.client.server.GameServer;
import dev.lumenmp.lobby.LobbyPlugin;
import dev.lumenmp.paper.TranslationKeys;
import dev.lumenmp.paper.sidebar.SidebarService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

public final class LobbySidebar {

    private static final long REFRESH_INTERVAL_SECONDS = 5;

    private static final TranslationKey SIDEBAR_KEY =
            TranslationKeys.BASE_KEY.append("lobby").append("sidebar");
    private static final TranslationKey TITLE_KEY = SIDEBAR_KEY.append("title");
    private static final TranslationKey RANK_KEY = SIDEBAR_KEY.append("rank");
    private static final TranslationKey COINS_KEY = SIDEBAR_KEY.append("coins");
    private static final TranslationKey HOSTING_TICKETS_KEY = SIDEBAR_KEY.append("hosting_tickets");
    private static final TranslationKey UNLIMITED_HOSTING_TICKETS_KEY =
            SIDEBAR_KEY.append("unlimited_hosting_tickets");
    private static final TranslationKey ONLINE_PLAYERS_KEY = SIDEBAR_KEY.append("online_players");
    private static final TranslationKey HUB_ID_KEY = SIDEBAR_KEY.append("hub_id");
    private static final TranslationKey FOOTER_KEY = SIDEBAR_KEY.append("footer");

    private final LobbyPlugin plugin;
    private final LumenClient client;
    private final SidebarService sidebarService;

    public LobbySidebar(final LobbyPlugin plugin) {
        this.plugin = plugin;
        this.client = plugin.engine().client();
        this.sidebarService = plugin.engine().sidebarService();
    }

    public void start() {
        this.plugin
                .getServer()
                .getAsyncScheduler()
                .runAtFixedRate(
                        this.plugin,
                        _ -> this.refresh(this.plugin.getServer().getOnlinePlayers()),
                        REFRESH_INTERVAL_SECONDS,
                        REFRESH_INTERVAL_SECONDS,
                        TimeUnit.SECONDS);
    }

    public void show(final Player player) {
        this.plugin.getServer().getAsyncScheduler().runNow(this.plugin, _ -> this.refresh(List.of(player)));
    }

    private void refresh(final Collection<? extends Player> players) {
        if (players.isEmpty()) {
            return;
        }

        final int onlinePlayers;
        try {
            onlinePlayers = this.countOnlinePlayers();
        } catch (final LumenException exception) {
            this.plugin.getLogger().warning("Could not count the online players: " + exception.getMessage());
            return;
        }

        for (final Player player : players) {
            try {
                this.refresh(player, onlinePlayers);
            } catch (final LumenException exception) {
                this.plugin
                        .getLogger()
                        .warning("Could not refresh the sidebar of " + player.getName() + ": "
                                + exception.getMessage());
            }
        }
    }

    private void refresh(final Player player, final int onlinePlayers) {
        this.client.profileService().findProfileById(player.getUniqueId()).ifPresent(profile -> {
            final RankType rankType = this.client.rankService().findPrimaryRankTypeByOwner(profile.id());
            final Component title = render(profile.locale(), TITLE_KEY);
            final List<Component> lines = this.lines(profile, rankType, onlinePlayers);
            player.getScheduler().run(this.plugin, _ -> this.display(player, title, lines), null);
        });
    }

    private void display(final Player player, final Component title, final List<Component> lines) {
        this.sidebarService.title(player, _ -> title);
        this.sidebarService.lines(player, _ -> lines);
    }

    private List<Component> lines(final Profile profile, final RankType rankType, final int onlinePlayers) {
        final Locale locale = profile.locale();
        final Component rank = GlobalTranslator.render(translatable(rankType.displayKey()), locale);
        final Component hostingTickets = rankType.unlimitedHostingTickets()
                ? render(locale, UNLIMITED_HOSTING_TICKETS_KEY)
                : render(locale, HOSTING_TICKETS_KEY, text(profile.hostingTickets()));

        final String serverName = this.plugin.engine().serverName();
        final String[] split = serverName.split("-");
        return List.of(
                empty(),
                render(locale, RANK_KEY, rank),
                render(locale, COINS_KEY, text(profile.coins())),
                hostingTickets,
                empty(),
                render(locale, ONLINE_PLAYERS_KEY, text(onlinePlayers)),
                render(locale, HUB_ID_KEY, text(split[split.length - 1])),
                empty(),
                render(locale, FOOTER_KEY));
    }

    private int countOnlinePlayers() {
        final String[] serverTypes = this.client.serverService().findAll().stream()
                .map(GameServer::type)
                .distinct()
                .toArray(String[]::new);
        return this.client.serverService().findPlayersByType(serverTypes).size();
    }

    private static Component render(final Locale locale, final TranslationKey key, final ComponentLike... args) {
        return GlobalTranslator.render(translatable(key.key()).arguments(args), locale);
    }
}
