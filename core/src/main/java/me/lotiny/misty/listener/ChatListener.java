package me.lotiny.misty.listener;

import io.fairyproject.bukkit.events.BukkitEventFilter;
import io.fairyproject.bukkit.events.BukkitEventNode;
import io.fairyproject.bukkit.metadata.Metadata;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.container.PreDestroy;
import io.fairyproject.event.EventNode;
import io.fairyproject.metadata.MetadataMap;
import io.papermc.paper.event.player.AsyncChatEvent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.GameSetting;
import me.lotiny.misty.api.game.registry.GameRegistry;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.impl.MainConfig;
import me.lotiny.misty.hook.PluginHookManager;
import me.lotiny.misty.hook.impl.rank.RankHook;
import me.lotiny.misty.utils.KeyEx;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.Permission;
import me.lotiny.misty.utils.TeamEx;
import me.lotiny.misty.utils.UHCUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

@InjectableComponent
@RequiredArgsConstructor
public class ChatListener {

    private final GameManager gameManager;
    private final PluginHookManager pluginHookManager;
    private final BukkitEventNode globalNode;

    private String teamPrefix;
    private String hostPrefix;
    private String modPrefix;

    private boolean chatFormat;

    private String normalFormat;
    private String teamFormat;
    private String spectatorFormat;

    private EventNode<PlayerEvent> eventNode;

    @PostInitialize
    public void onPostInit() {
        MainConfig config = Config.getMainConfig();
        this.teamPrefix = LegacyAdventureUtil.fromLegacy(config.getChatPrefix().getTeamPrefix(), '&');
        this.hostPrefix = LegacyAdventureUtil.fromLegacy(config.getChatPrefix().getHostPrefix(), '&');
        this.modPrefix = LegacyAdventureUtil.fromLegacy(config.getChatPrefix().getModPrefix(), '&');

        this.chatFormat = config.getChatFormat().isEnabled();

        this.normalFormat = config.getChatFormat().getNormal();
        this.teamFormat = config.getChatFormat().getTeam();
        this.spectatorFormat = config.getChatFormat().getSpectator();

        this.eventNode = EventNode.type("chat-listeners", BukkitEventFilter.PLAYER);

        eventNode.addListener(AsyncChatEvent.class, event -> {
            Player player = event.getPlayer();
            UUID uuid = player.getUniqueId();
            GameRegistry registry = gameManager.getRegistry();
            MetadataMap meta = Metadata.provideForPlayer(player);

            if (handleTeamChat(event, meta)) return;
            if (handleMutedChat(event, player, registry)) return;

            handleGlobalChat(event, player, uuid, registry);
        });

        globalNode.addChild(eventNode);
    }

    @PreDestroy
    public void onPreDestroy() {
        globalNode.removeChild(eventNode);
    }

    private boolean handleTeamChat(AsyncChatEvent event, MetadataMap meta) {
        boolean isTeamChat = meta.getOrDefault(TeamEx.TEAM_CHAT, false);
        if (!isTeamChat) {
            return false;
        }

        Team team = meta.getOrNull(KeyEx.TEAM_KEY);
        if (team != null && gameManager.getGame().getSetting().getTeamSize() != 1) {
            if (chatFormat) {
                setChatFormat(event, teamFormat);
            }

            event.viewers().clear();
            team.getMembers(false).stream()
                    .map(Bukkit::getPlayer)
                    .filter(Objects::nonNull)
                    .forEach(event.viewers()::add);

            return true;
        }

        meta.put(TeamEx.TEAM_CHAT, false);
        return false;
    }

    private boolean handleMutedChat(AsyncChatEvent event, Player player, GameRegistry registry) {
        if (!registry.isChatMuted()) {
            return false;
        }

        if (!player.hasPermission(Permission.HOST_PERMISSION)) {
            event.setCancelled(true);
            player.sendRichMessage(Message.CHAT_DISABLED);
            return true;
        }

        return false;
    }

    private void handleGlobalChat(AsyncChatEvent event, Player player, UUID uuid, GameRegistry registry) {
        boolean isSpectator = !player.hasPermission(Permission.HOST_PERMISSION) && !UHCUtils.isAlive(uuid);
        if (chatFormat) {
            setChatFormat(event, isSpectator ? spectatorFormat : normalFormat);
        }

        if (isSpectator) {
            event.viewers().clear();
            registry.getSpectators().stream()
                    .map(Bukkit::getPlayer)
                    .filter(Objects::nonNull)
                    .forEach(event.viewers()::add);
        }
    }

    private void setChatFormat(AsyncChatEvent event, @NotNull String format) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        RankHook rank = pluginHookManager.getRankHook();

        String prefix = "";
        GameSetting setting = gameManager.getGame().getSetting();
        if (setting.getTeamSize() > 1) {
            Team team = UHCUtils.getTeam(player);
            if (team != null) {
                prefix = teamPrefix.replace("<id>", String.valueOf(team.getId()));
            }
        } else if (!UHCUtils.isAlive(uuid)) {
            GameRegistry registry = gameManager.getRegistry();
            if (registry.getHost() != null && registry.getHost().getUniqueId().equals(uuid)) {
                prefix = hostPrefix;
            } else if (player.hasPermission(Permission.HOST_PERMISSION)) {
                prefix = modPrefix;
            }
        }

        String rankPrefix = rank.getRankPrefix(uuid);
        String rankColor = rank.getRankColor(uuid);
        String rankSuffix = rank.getRankSuffix(uuid);

        String formatted = pluginHookManager.replace(
                player,
                format.replace("<prefix>", prefix + rankPrefix)
                        .replace("<player>", rankColor + player.getName())
                        .replace("<suffix>", rankSuffix));

        event.renderer((source, sourceDisplayName, message, viewer) ->
                LegacyAdventureUtil.decode(formatted, Placeholder.component("message", message)));
    }
}
