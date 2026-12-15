package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.bukkit.util.BukkitPos;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.mc.util.Position;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.customitem.CustomItem;
import me.lotiny.misty.api.customitem.CustomItemRegistry;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.GameState;
import me.lotiny.misty.api.game.registry.GameRegistry;
import me.lotiny.misty.api.scenario.ScenarioManager;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.impl.MainConfig;
import me.lotiny.misty.provider.menus.staff.SettingsMenu;
import me.lotiny.misty.storage.StorageRegistry;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.TeamEx;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.World;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;

import java.util.UUID;

@InjectableComponent
@RequiredArgsConstructor
@Command(
        value = {"uhc", "game"},
        permissionNode = "misty.command.uhc")
@CommandPresence(MistyPresenceProvider.class)
public class UHCCommand extends AbstractCommand {

    private final GameManager gameManager;
    private final ScenarioManager scenarioManager;
    private final StorageRegistry storageRegistry;
    private final CustomItemRegistry customItemRegistry;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/uhc host <player> <gray>- <white>Set or remove game's host",
                "<#74D2ED>/uhc settings <gray>- <white>Open main uhc settings",
                "<#74D2ED>/uhc setspawn <gray>- <white>Set main lobby spawn",
                "<#74D2ED>/uhc checkbp <player> <gray>- <white>Open player's team backpack",
                "<#74D2ED>/uhc clearlag <gray>- <white>Kill all animals and monster",
                "<#74D2ED>/uhc customitem <item> <gray>- <white>Give yourself a customcraft",
                "<#74D2ED>/uhc forcepvp <gray>- <white>Force pvp to be enabled",
                "<#74D2ED>/uhc forcefinalheal <gray>- <white>Force final heal to be executed",
                Message.CHAT_BAR);
    }

    @Command("settings")
    public void onSetting(BukkitCommandContext context) {
        mustBePlayer(context, player -> new SettingsMenu().open(player));
    }

    @Command({"setspawn", "setlobby"})
    public void onSetSpawn(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            Position position = BukkitPos.toMCPos(player.getLocation());
            MainConfig config = Config.getMainConfig();
            config.setLobbyLocation(BukkitPos.toBukkitLocation(position));
            config.save();
            player.sendRichMessage(Message.SET_SPAWN);
        });
    }

    @Command("clearlag")
    public void onClearLag(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            World world = player.getWorld();

            for (Entity entity : world.getEntities()) {
                if (entity instanceof Monster || entity instanceof Animals) {
                    entity.remove();
                }
            }

            player.sendRichMessage(Message.CLEAR_LAG.replace("<world>", world.getName()));
        });
    }

    @Command("checkbp")
    public void onCheckBp(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            if (gameManager.getGame().getSetting().getTeamSize() == 1) {
                player.sendRichMessage(Message.TEAM_DISABLED);
                return;
            }

            Team team = UHCUtils.getTeam(target);
            if (team == null) {
                player.sendRichMessage(Message.TEAM_NOT_FOUND);
                return;
            }

            player.openInventory(team.getStorage().getOrThrow(TeamEx.TEAM_INVENTORY));
        });
    }

    @Command("host")
    public void onHost(BukkitCommandContext context, @Arg("target") Player target) {
        mustBePlayer(context, player -> {
            GameRegistry registry = gameManager.getRegistry();
            UUID uuid = target.getUniqueId();

            if (registry.getHost() == null) {
                registry.setHost(storageRegistry.getProfile(uuid));
                player.sendRichMessage(Message.HOST_SET_HOST.replace("<target>", target.getName()));
            } else {
                if (registry.getHost().getUniqueId().equals(uuid)) {
                    registry.setHost(null);
                    player.sendRichMessage(Message.HOST_REMOVE_HOST.replace("<target>", target.getName()));
                } else {
                    player.sendRichMessage(Message.HOST_ALREADY_HAVE_HOST.replace(
                            "<host>", registry.getHost().getName()));
                }
            }
        });
    }

    @Command("customitem")
    public void onCustomItem(BukkitCommandContext context, @Arg("item") CustomItem customItem) {
        mustBePlayer(context, player -> {
            if (gameManager.getRegistry().getState() != GameState.INGAME) {
                player.sendRichMessage(Message.WRONG_STATE);
                return;
            }

            if (!scenarioManager.isEnabled("Custom Craft")) {
                player.sendRichMessage(Message.SCENARIO_NOT_ENABLED.replace("<scenario>", "Custom Craft"));
                return;
            }

            player.getInventory().addItem(customItemRegistry.createResult(customItem));
            player.sendRichMessage("<green>You received x1 " + customItem.getName() + "!");
        });
    }

    @Command("forcepvp")
    public void onForcePvp(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            if (gameManager.getRegistry().isPvpEnabled()) {
                player.sendRichMessage("<red>PvP is already enabled!");
                return;
            }

            gameManager.endGracePeriod();
        });
    }

    @Command("forcefinalheal")
    public void onForceFinalHeal(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            if (gameManager.getRegistry().isFinalHealHappened()) {
                player.sendRichMessage("<red>Final Heal is already happened!");
                return;
            }

            gameManager.executeFinalHeal();
        });
    }
}
