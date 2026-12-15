package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.manager.leaderboard.Leaderboard;
import me.lotiny.misty.manager.leaderboard.LeaderboardHologram;
import me.lotiny.misty.storage.StorageRegistry;
import me.lotiny.misty.utils.Message;

@InjectableComponent
@RequiredArgsConstructor
@Command(
        value = {"uhchologram", "uhcholo", "uhcholograms"},
        permissionNode = "misty.command.hologram")
@CommandPresence(MistyPresenceProvider.class)
public class HologramCommand extends AbstractCommand {

    private final StorageRegistry storageRegistry;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/uhcholo create <leaderboard> <gray>- <white>Create a leaderboard hologram",
                "<#74D2ED>/uhcholo delete <leaderboard> <gray>- <white>Delete a leaderboard hologram",
                Message.CHAT_BAR);
    }

    @Command("create")
    public void onCreate(BukkitCommandContext context, @Arg("leaderboard") Leaderboard leaderboard) {
        mustBePlayer(context, player -> {
            storageRegistry
                    .getLeaderboardHologramStorage()
                    .getAsync(leaderboard.getStatType().getData())
                    .thenAccept(hologram -> {
                        if (hologram.getHologram() != null) {
                            hologram.move(player.getLocation());
                        }

                        hologram.spawn();
                    });

            player.sendRichMessage(Message.HOLOGRAM_CREATE.replace("<type>", leaderboard.getDisplayName()));
        });
    }

    @Command("delete")
    public void onDelete(BukkitCommandContext context, @Arg("leaderboard") Leaderboard leaderboard) {
        mustBePlayer(context, player -> {
            LeaderboardHologram hologram = storageRegistry
                    .getLeaderboardHologramStorage()
                    .get(leaderboard.getStatType().getData());
            storageRegistry.getLeaderboardHologramStorage().delete(hologram);
            hologram.remove();

            player.sendRichMessage(Message.HOLOGRAM_DELETE.replace("<type>", leaderboard.getDisplayName()));
        });
    }
}
