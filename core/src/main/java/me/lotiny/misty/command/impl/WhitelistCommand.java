package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.registry.GameRegistry;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.utils.Message;

import java.util.List;

@InjectableComponent
@RequiredArgsConstructor
@Command(
        value = {"whitelist", "wl"},
        permissionNode = "misty.command.whitelist")
@CommandPresence(MistyPresenceProvider.class)
public class WhitelistCommand extends AbstractCommand {

    private final GameManager gameManager;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/wl add <player> <gray>- <white>Add player to whitelist",
                "<#74D2ED>/wl remove <player> <gray>- <white>Remove player from whitelist",
                "<#74D2ED>/wl toggle <gray>- <white>Toggle enable/disable whitelist",
                "<#74D2ED>/wl list <gray>- <white>List all whitelisted players",
                Message.CHAT_BAR);
    }

    @Command("add")
    public void onAdd(BukkitCommandContext context, @Arg("target") String target) {
        List<String> whitelistPlayers = gameManager.getRegistry().getWhitelistPlayers();
        if (whitelistPlayers.contains(target)) {
            context.sendMessage(
                    MessageType.INFO, Message.WHITELIST_PLAYER_ALREADY_WHITELISTED.replace("<player>", target));
        } else {
            whitelistPlayers.add(target);
            context.sendMessage(MessageType.INFO, Message.WHITELIST_ADD.replace("<player>", target));
        }
    }

    @Command("remove")
    public void onRemove(BukkitCommandContext context, @Arg("target") String target) {
        List<String> whitelistPlayers = gameManager.getRegistry().getWhitelistPlayers();
        if (whitelistPlayers.remove(target)) {
            context.sendMessage(MessageType.INFO, Message.WHITELIST_REMOVE.replace("<player>", target));
        } else {
            context.sendMessage(MessageType.INFO, Message.WHITELIST_PLAYER_NOT_WHITELISTED.replace("<player>", target));
        }
    }

    @Command("toggle")
    public void onToggle(BukkitCommandContext context) {
        GameRegistry registry = gameManager.getRegistry();
        registry.setWhitelist(context.getSender(), !registry.isWhitelist());
    }

    @Command("list")
    public void onList(BukkitCommandContext context) {
        List<String> whitelistPlayers = gameManager.getRegistry().getWhitelistPlayers();
        if (whitelistPlayers.isEmpty()) {
            context.sendMessage(MessageType.INFO, Message.WHITELIST_EMPTY);
        } else {
            StringBuilder message = new StringBuilder();
            message.append(" \n");
            message.append(" <#74D2ED>Whitelisted Players<white>:\n");
            for (String wlPlayer : whitelistPlayers) {
                message.append("<gray>- <#607B89>").append(wlPlayer).append("\n");
            }
            message.append(" \n");

            context.sendMessage(MessageType.INFO, message.toString());
        }
    }
}
