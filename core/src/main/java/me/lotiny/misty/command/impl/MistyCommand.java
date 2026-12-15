package me.lotiny.misty.command.impl;

import io.fairyproject.bootstrap.bukkit.BukkitPlugin;
import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.profile.Profile;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.api.team.TeamManager;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.storage.StorageRegistry;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.Permission;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@InjectableComponent
@RequiredArgsConstructor
@Command({"misty", "fo32jf02834jv3nnwffwe78"})
@CommandPresence(MistyPresenceProvider.class)
public class MistyCommand extends AbstractCommand {

    private final GameManager gameManager;
    private final TeamManager teamManager;
    private final StorageRegistry storageRegistry;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                " ",
                "&aMisty &fversion &a" + BukkitPlugin.INSTANCE.getDescription().getVersion(),
                "&fAuthor: &aLotiny",
                "&fWebsite: &ahttps://github.com/Lotiny",
                " ");
    }

    @Command(value = "teaminfo", permissionNode = Permission.HOST_PERMISSION)
    public void onTeamInfo(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            Team team = UHCUtils.getTeam(target);
            if (team == null) {
                player.sendRichMessage("<red>" + target.getName() + " is not in a team!");
                return;
            }

            player.sendRichMessage("Team #" + team.getId());
            team.getMembers(false).forEach(uuid -> {
                Player member = Bukkit.getPlayer(uuid);
                if (member != null) {
                    player.sendRichMessage("- " + member.getName() + " (" + member.getUniqueId() + ")");
                }
            });
        });
    }

    @Command(value = "listteam", permissionNode = Permission.HOST_PERMISSION)
    public void onListTeam(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            Map<Integer, Team> teams = teamManager.getTeams();

            player.sendRichMessage(Message.CHAT_BAR);
            player.sendRichMessage("<green>Total Team <gray>= <#74D2ED>" + teams.size());
            teams.values().forEach(team -> {
                player.sendRichMessage("<gray>- <dark_green>Team #" + team.getId());
            });
            player.sendRichMessage(Message.CHAT_BAR);
        });
    }

    @Command(value = "listalive", permissionNode = Permission.HOST_PERMISSION)
    public void onListAlive(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            List<UUID> players = gameManager.getRegistry().getAlivePlayers();

            player.sendRichMessage(Message.CHAT_BAR);
            player.sendRichMessage("<green>Total Alive <gray>= <#74D2ED>" + players.size());
            sendList(player, players);
        });
    }

    @Command(value = "listspec", permissionNode = Permission.HOST_PERMISSION)
    public void onListSpec(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            List<UUID> players = gameManager.getRegistry().getSpectators();

            player.sendRichMessage(Message.CHAT_BAR);
            player.sendRichMessage("<green>Total Spectators <gray>= <#74D2ED>" + players.size());
            sendList(player, players);
        });
    }

    @Command(value = "checkwinner", permissionNode = Permission.HOST_PERMISSION)
    public void onCheckWinner(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            if (!gameManager.checkWinner()) {
                player.sendRichMessage("<red>Game is not ended. Use '/misty listteam' to check alive teams.");
            }
        });
    }

    private void sendList(Player player, List<UUID> players) {
        players.forEach(uuid -> {
            Player target = Bukkit.getPlayer(uuid);
            if (target == null) {
                Profile profile = storageRegistry.getProfile(uuid);
                player.sendRichMessage("<gray>- <dark_red>" + profile.getName());
            } else {
                player.sendRichMessage("<gray>- <dark_green>" + target.getName());
            }
        });
        player.sendRichMessage(Message.CHAT_BAR);
    }
}
