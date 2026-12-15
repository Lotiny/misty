package me.lotiny.misty.utils;

import com.lunarclient.apollo.common.location.ApolloLocation;
import com.lunarclient.apollo.module.team.TeamMember;
import io.papermc.paper.event.player.AsyncChatEvent;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;

import java.awt.Color;
import java.util.Collection;

/**
 * Bridge for Paper and Apollo APIs that take or return unrelocated {@code net.kyori.adventure}
 * types. This class lives in the {@code paper} source set so ShadowJar does not relocate its
 * Adventure references to {@code io.fairyproject.libs.kyori}.
 */
@UtilityClass
public class PaperAdventure {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final Component HEALTH_DISPLAY_NAME = MINI_MESSAGE.deserialize("<red>❤");

    private static Component deserialize(String miniMessage) {
        return miniMessage == null ? null : MINI_MESSAGE.deserialize(miniMessage);
    }

    public void setJoinMessage(PlayerJoinEvent event, String miniMessage) {
        event.joinMessage(deserialize(miniMessage));
    }

    public void setQuitMessage(PlayerQuitEvent event, String miniMessage) {
        event.quitMessage(deserialize(miniMessage));
    }

    public String getDeathMessagePlain(PlayerDeathEvent event) {
        Component deathMessage = event.deathMessage();
        return deathMessage == null
                ? null
                : PlainTextComponentSerializer.plainText().serialize(deathMessage);
    }

    public void setDeathMessage(PlayerDeathEvent event, String miniMessage) {
        event.deathMessage(deserialize(miniMessage));
    }

    public void forwardDeathMessage(PlayerDeathEvent event, Collection<Player> recipients) {
        Component deathMessage = event.deathMessage();
        if (deathMessage == null) {
            return;
        }
        for (Player recipient : recipients) {
            recipient.sendMessage(deathMessage);
        }
    }

    public void disallow(AsyncPlayerPreLoginEvent event, AsyncPlayerPreLoginEvent.Result result, String miniMessage) {
        event.disallow(result, deserialize(miniMessage));
    }

    public void kick(Player player, String miniMessage) {
        player.kick(deserialize(miniMessage));
    }

    public void setCustomName(Entity entity, String miniMessage) {
        entity.customName(deserialize(miniMessage));
    }

    public void setDisplayName(ItemMeta meta, String miniMessage) {
        meta.displayName(deserialize(miniMessage));
    }

    public Inventory createInventory(InventoryHolder owner, int size, String title) {
        return Bukkit.createInventory(owner, size, Component.text(title));
    }

    @SuppressWarnings("UnstableApiUsage")
    public InventoryView openCraftingTable(Player player, String title) {
        InventoryView view = MenuType.CRAFTING.create(player, Component.text(title));
        player.openInventory(view);
        return view;
    }

    public void ensureHealthBelowName(Scoreboard board) {
        Objective objective = board.getObjective(DisplaySlot.BELOW_NAME);
        if (objective == null) {
            objective =
                    board.registerNewObjective("showHealth", Criteria.HEALTH, HEALTH_DISPLAY_NAME, RenderType.HEARTS);
            objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
        } else if (!HEALTH_DISPLAY_NAME.equals(objective.displayName())) {
            objective.displayName(HEALTH_DISPLAY_NAME);
        }
    }

    public void setChatRenderer(AsyncChatEvent event, String formattedMiniMessage) {
        event.renderer((source, sourceDisplayName, message, viewer) ->
                MINI_MESSAGE.deserialize(formattedMiniMessage, Placeholder.component("message", message)));
    }

    public TeamMember createApolloTeamMember(Player member) {
        Location location = member.getLocation();
        World world = location.getWorld();
        if (world == null) {
            return TeamMember.builder().build();
        }

        return TeamMember.builder()
                .playerUuid(member.getUniqueId())
                .displayName(Component.text()
                        .content(member.getName())
                        .color(NamedTextColor.WHITE)
                        .build())
                .markerColor(Color.GREEN)
                .location(ApolloLocation.builder()
                        .world(world.getName())
                        .x(location.getX())
                        .y(location.getY())
                        .z(location.getZ())
                        .build())
                .build();
    }
}
