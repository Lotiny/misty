package me.lotiny.misty.command.impl.team;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.mc.MCPlayer;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.GameState;
import me.lotiny.misty.api.game.registry.GameRegistry;
import me.lotiny.misty.api.scenario.ScenarioManager;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.api.team.TeamManager;
import me.lotiny.misty.api.team.invitation.TeamInvitation;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.team.invitation.TeamInvitationImpl;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.TeamEx;
import me.lotiny.misty.utils.UHCUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

@InjectableComponent
@RequiredArgsConstructor
@Command({"team", "t", "party", "p"})
@CommandPresence(MistyPresenceProvider.class)
public class TeamCommand extends AbstractCommand {

    private final GameManager gameManager;
    private final ScenarioManager scenarioManager;
    private final TeamManager teamManager;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/team create <gray>- <white>Create team",
                "<#74D2ED>/team invite <player> <gray>- <white>Send team invite to player",
                "<#74D2ED>/team list <player> <gray>- <white>View player's team information",
                "<#74D2ED>/team random <gray>- <white>Toggle on/off random teammate",
                "<#74D2ED>/team leave <gray>- <white>Leave from the team",
                "<#74D2ED>/team accept <player> <gray>- <white>Accept and join the team",
                "<#74D2ED>/team request <player> <gray>- <white>Send request to join the team",
                "<#74D2ED>/sendcoords <gray>- <white>Send your coordinate to team member",
                "<#74D2ED>/tc <gray>- <white>Toggle team chat",
                Message.CHAT_BAR);
    }

    @Command("create")
    public void onCreate(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            if (isTeamDisabled(player)) return;

            if (gameManager.getRegistry().getState() != GameState.LOBBY) {
                player.sendRichMessage(Message.WRONG_STATE);
                return;
            }

            if (UHCUtils.getTeam(player) != null) {
                player.sendRichMessage(Message.TEAM_ALREADY_IN_TEAM);
                return;
            }

            teamManager.createTeam(player);
        });
    }

    @Command("invite")
    public void onInvite(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            if (isTeamDisabled(player)) return;

            Team team = UHCUtils.getTeam(player);
            if (team == null) {
                team = teamManager.createTeam(player);
            }

            Team targetTeam = UHCUtils.getTeam(target);
            if (team.getMembers(false).contains(target.getUniqueId())
                    || targetTeam != null && targetTeam.getMembers(true).size() > 1) {
                player.sendRichMessage(Message.TEAM_INVITE_CANT);
                return;
            }

            if (team.getMembers(true).size()
                    >= gameManager.getGame().getSetting().getTeamSize()) {
                player.sendRichMessage(Message.TEAM_FULL);
                return;
            }

            GameRegistry registry = gameManager.getRegistry();
            if (registry.getState() == GameState.INGAME
                    && teamManager.getTeams().size() == 2) {
                player.sendRichMessage(Message.WRONG_STATE);
                return;
            }

            List<TeamInvitation> invitations = teamManager.getInvitations();
            if (!invitations.isEmpty()) {
                invitations.stream()
                        .filter(invitation -> invitation.getInvited().equals(player)
                                && invitation.getInviter().equals(target))
                        .findFirst()
                        .ifPresent(teamInvitationImpl -> player.sendRichMessage(Message.TEAM_INVITE_ALREADY_SEND));
            }

            TeamInvitationImpl invitation = new TeamInvitationImpl(player, target, team);
            invitation.send();

            teamManager.getInvitations().add(invitation);
        });
    }

    @Command("accept")
    public void onAccept(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            if (isTeamDisabled(player)) return;

            Team team = UHCUtils.getTeam(player);
            if (team != null && team.getMembers(true).size() != 1) {
                player.sendRichMessage(Message.TEAM_ALREADY_IN_TEAM);
                return;
            }

            List<TeamInvitation> invitations = teamManager.getInvitations();
            if (invitations.isEmpty()) {
                player.sendRichMessage(Message.TEAM_JOIN_FAILED);
                return;
            }

            TeamInvitation teamInvitation = invitations.stream()
                    .filter(invitation -> invitation.getInvited().equals(player)
                            && invitation.getInviter().equals(target))
                    .findFirst()
                    .orElse(null);
            if (teamInvitation == null) {
                player.sendRichMessage(Message.TEAM_JOIN_FAILED);
                return;
            }

            teamInvitation.accept();
        });
    }

    @Command("leave")
    public void onLeave(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            if (isTeamDisabled(player)) return;

            Team team = UHCUtils.getTeam(player);
            if (team == null) {
                player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
                return;
            }

            if (gameManager.getRegistry().getState() != GameState.LOBBY) {
                player.sendRichMessage(Message.WRONG_STATE);
                return;
            }

            team.removeMember(player);

            if (team.getMembers(true).isEmpty()) {
                teamManager.getTeams().remove(team.getId());
            }
        });
    }

    @Command({"list", "info"})
    public void onList(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            if (gameManager.getGame().getSetting().getTeamSize() == 1) {
                player.sendRichMessage(Message.TEAM_DISABLED);
                return;
            }

            Team team = UHCUtils.getTeam(target);
            if (team == null) {
                player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
                return;
            }

            player.sendRichMessage("<green>Team #" + team.getId() + " Members:");
            team.getMembers(false).forEach(uuid -> {
                Player member = Bukkit.getPlayer(uuid);
                if (member != null) {
                    if (UHCUtils.isAlive(uuid)) {
                        player.sendRichMessage("- <green>" + member.getName());
                    } else {
                        player.sendRichMessage("- <red>" + member.getName());
                    }
                }
            });
        });
    }

    @Command("random")
    public void onRandom(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            if (isTeamDisabled(player)) return;

            Team team = UHCUtils.getTeam(player);
            if (team == null) {
                player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
                return;
            }

            if (gameManager.getRegistry().getState() != GameState.LOBBY) {
                player.sendRichMessage(Message.WRONG_STATE);
                return;
            }

            boolean isFill = team.getStorage().getOrThrow(TeamEx.TEAM_FILL);
            team.getStorage().put(TeamEx.TEAM_FILL, !isFill);
            player.sendRichMessage(isFill ? Message.TEAM_RANDOM_DISABLED : Message.TEAM_RANDOM_ENABLED);
        });
    }

    @Command("request")
    public void onRequest(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            if (isTeamDisabled(player)) return;

            Team team = UHCUtils.getTeam(player);
            if (team.getMembers(true).size() > 1) {
                player.sendRichMessage(Message.TEAM_ALREADY_IN_TEAM);
                return;
            }

            Team targetTeam = UHCUtils.getTeam(target);
            if (team == targetTeam) return;

            if (targetTeam == null) {
                player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
                return;
            }

            if (targetTeam.getMembers(true).size()
                    >= gameManager.getGame().getSetting().getTeamSize()) {
                player.sendRichMessage(Message.TEAM_FULL);
                return;
            }

            player.sendRichMessage("<green>You've send request to join " + target.getName() + "'s team!");

            MCPlayer mcTarget = MCPlayer.from(target);
            if (mcTarget != null) {
                Component component = Component.text()
                        .append(LegacyAdventureUtil.decode(Message.CHAT_BAR))
                        .appendNewline()
                        .append(LegacyAdventureUtil.decode(
                                "<#74D2ED>" + player.getName() + "<#607B89> is requesting to join your team."))
                        .appendNewline()
                        .append(LegacyAdventureUtil.decode("&7Click to invite this player &a[Invite]"))
                        .appendNewline()
                        .append(LegacyAdventureUtil.decode(Message.CHAT_BAR))
                        .clickEvent(ClickEvent.runCommand("/team invite " + player.getName()))
                        .hoverEvent(HoverEvent.showText(
                                Component.text("Click to invite this player", NamedTextColor.GREEN)))
                        .asComponent();

                mcTarget.sendMessage(component);
            }
        });
    }

    private boolean isTeamDisabled(Player player) {
        if (gameManager.getGame().getSetting().getTeamSize() == 1
                || scenarioManager.isEnabled("Red vs Blue")
                || scenarioManager.isEnabled("Love At First Sight")) {
            player.sendRichMessage(Message.TEAM_DISABLED);
            return true;
        }
        return false;
    }
}
