package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.bukkit.util.BukkitPos;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.mc.util.Position;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.impl.PracticeConfig;
import me.lotiny.misty.manager.PracticeManager;
import me.lotiny.misty.utils.Message;

@InjectableComponent
@RequiredArgsConstructor
@Command({"practice", "prac"})
@CommandPresence(MistyPresenceProvider.class)
public class PracticeCommand extends AbstractCommand {

    private final PracticeManager practiceManager;

    @Command("#")
    public void onCommand(BukkitCommandContext commandContext) {
        BukkitCommandContext context = commandContext.as(BukkitCommandContext.class);
        mustBePlayer(context, player -> {
            if (practiceManager.isInPractice(player)) {
                practiceManager.leave(player);
            } else {
                practiceManager.join(player);
            }
        });
    }

    @Command(value = "help", permissionNode = "misty.command.practice")
    public void onHelp(BukkitCommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/practice toggle <gray>- <white>Toggle enable/disable practice arena",
                "<#74D2ED>/practice help <gray>- <white>Show this page",
                "<#74D2ED>/practice setmax <number> <gray>- <white>Set practice's max slot",
                "<#74D2ED>/practice setkit <gray>- <white>Set practice's kit",
                "<#74D2ED>/practice setlocation <gray>- <white>Set practice's location",
                Message.CHAT_BAR);
    }

    @Command(value = "setlocation", permissionNode = "misty.command.practice")
    public void onSetLocation(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            Position position = BukkitPos.toMCPos(player.getLocation());
            Config.getPracticeConfig().setLocation(BukkitPos.toBukkitLocation(position));
            player.sendRichMessage(Message.PRACTICE_SET_LOCATION);
        });
    }

    @Command(value = "setkit", permissionNode = "misty.command.practice")
    public void onSetKit(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            PracticeConfig config = Config.getPracticeConfig();
            config.getKit().setArmors(player.getInventory().getArmorContents());
            config.getKit().setItems(player.getInventory().getContents());
            config.save();

            player.sendRichMessage(Message.PRACTICE_SET_KIT);
        });
    }

    @Command(value = "setmax", permissionNode = "misty.command.practice")
    public void onSetMax(BukkitCommandContext context, @Arg("amount") int amount) {
        practiceManager.setMaxPlayers(amount);
        context.sendMessage(
                MessageType.INFO, Message.PRACTICE_SET_MAX_PLAYERS.replace("<amount>", String.valueOf(amount)));
    }

    @Command(value = "toggle", permissionNode = "misty.command.practice")
    public void onToggle(BukkitCommandContext context) {
        practiceManager.setOpened(!practiceManager.isOpened(), context.getSender());
    }
}
