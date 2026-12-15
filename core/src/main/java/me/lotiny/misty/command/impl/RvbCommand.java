package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.scenario.ScenarioManager;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.api.team.TeamManager;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.utils.Message;
import org.bukkit.entity.Player;

@InjectableComponent
@RequiredArgsConstructor
@Command(value = "rvb", permissionNode = "misty.command.rvb")
@CommandPresence(MistyPresenceProvider.class)
public class RvbCommand extends AbstractCommand {

    private static final String RED_VS_BLUE = "Red vs Blue";
    private static final String SCENARIO_PLACEHOLDER = "<scenario>";
    private final TeamManager teamManager;
    private final ScenarioManager scenarioManager;
    private String redCaptainName = "None";
    private String blueCaptainName = "None";

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/rvb red <player> <gray>- <white>Assign a player to be the red team captain",
                "<#74D2ED>/rvb blue <player> <gray>- <white>Assign a player to be the blue team captain",
                "<#74D2ED>/rvb reset <gray>- <white>Reset the team captains",
                "<#74D2ED>/rvb info <gray>- <white>Get information about the team captains",
                Message.CHAT_BAR);
    }

    @Command("red")
    public void onRed(BukkitCommandContext context, @Arg("player") Player player) {
        if (!scenarioManager.isEnabled(RED_VS_BLUE)) {
            context.sendMessage(
                    MessageType.ERROR, Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        Team redTeam = teamManager.createTeam(0, player);
        if (redTeam == null) {
            context.sendMessage(MessageType.ERROR, Message.RVB_ALREADY_HAVE_CAPTAIN_RED);
            return;
        }

        redCaptainName = player.getName();
        context.sendMessage(MessageType.INFO, Message.RVB_ASSIGN_CAPTAIN_RED.replace("<player>", player.getName()));
    }

    @Command("blue")
    public void onBlue(BukkitCommandContext context, @Arg("player") Player player) {
        if (!scenarioManager.isEnabled(RED_VS_BLUE)) {
            context.sendMessage(
                    MessageType.ERROR, Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        Team blueTeam = teamManager.createTeam(1, player);
        if (blueTeam == null) {
            context.sendMessage(MessageType.ERROR, Message.RVB_ALREADY_HAVE_CAPTAIN_BLUE);
            return;
        }

        blueCaptainName = player.getName();
        context.sendMessage(MessageType.INFO, Message.RVB_ASSIGN_CAPTAIN_BLUE.replace("<player>", player.getName()));
    }

    @Command("reset")
    public void onRemove(BukkitCommandContext context) {
        if (!scenarioManager.isEnabled(RED_VS_BLUE)) {
            context.sendMessage(
                    MessageType.ERROR, Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        teamManager.getTeams().values().forEach(teamManager::deleteTeam);
        redCaptainName = "None";
        blueCaptainName = "None";
        context.sendMessage(MessageType.INFO, Message.RVB_RESET_CAPTAINS);
    }

    @Command("info")
    public void onInfo(BukkitCommandContext context) {
        if (!scenarioManager.isEnabled(RED_VS_BLUE)) {
            context.sendMessage(
                    MessageType.ERROR, Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>Red Team Captain: <white>" + redCaptainName,
                "<#74D2ED>Blue Team Captain: <white>" + blueCaptainName,
                Message.CHAT_BAR);
    }
}
