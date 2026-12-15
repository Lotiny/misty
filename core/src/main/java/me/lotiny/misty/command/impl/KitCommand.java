package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.kit.Kit;
import me.lotiny.misty.kit.KitManager;
import me.lotiny.misty.provider.menus.user.KitMenu;
import me.lotiny.misty.utils.Message;

@InjectableComponent
@RequiredArgsConstructor
@Command(value = "kit", permissionNode = "misty.command.kit")
public class KitCommand extends AbstractCommand {

    private final KitManager kitManager;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/kit gui <gray>- <white>Open Kit gui",
                "<#74D2ED>/kit default <id> <gray>- <white>Set the kit to default kit",
                Message.CHAT_BAR);
    }

    @Command("gui")
    public void onGui(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            new KitMenu().open(player);
        });
    }

    @Command("default")
    public void onDefault(BukkitCommandContext context, @Arg("id") int id) {
        Kit kit = kitManager.getKit(id);
        if (kit == null) {
            context.sendMessage(MessageType.ERROR, "This kit doesn't exist.");
            return;
        }

        kitManager.setDefaultKit(id);
        context.sendMessage(MessageType.INFO, "&aSuccessfully set default kit to Kit #" + id);
    }
}
