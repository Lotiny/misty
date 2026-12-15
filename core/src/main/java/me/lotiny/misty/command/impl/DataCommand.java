package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.CommandContext;
import io.fairyproject.command.MessageType;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.command.annotation.CommandPresence;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.profile.Profile;
import me.lotiny.misty.api.profile.stats.StatType;
import me.lotiny.misty.api.profile.stats.Stats;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.command.MistyPresenceProvider;
import me.lotiny.misty.storage.StorageRegistry;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.Utilities;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@InjectableComponent
@RequiredArgsConstructor
@Command(value = "data", permissionNode = "misty.command.data")
@CommandPresence(MistyPresenceProvider.class)
public class DataCommand extends AbstractCommand {

    private final StorageRegistry storageRegistry;

    @Override
    public void onHelp(CommandContext context) {
        context.sendMessage(
                MessageType.INFO,
                Message.CHAT_BAR,
                "<#74D2ED>/data wipe <gray>- <white>Reset all players data",
                "<#74D2ED>/data reset <player> <gray>- <white>Reset player data",
                "<#74D2ED>/data add <player> <data> <amount> <gray>- <white>Add player data",
                "<#74D2ED>/data remove <player> <data> <amount> <gray>- <white>Remove player data",
                "<#74D2ED>/data set <player> <data> <amount> <gray>- <white>Set player data",
                Message.CHAT_BAR);
    }

    @Command("wipe")
    public void onWipe(BukkitCommandContext context) {
        storageRegistry.getProfileStorage().deleteAllAsync();
        context.sendMessage(MessageType.INFO, "All player data has been dropped.");
    }

    @Command("reset")
    public void onReset(BukkitCommandContext context, @Arg("target") Profile profile) {
        storageRegistry.getProfileStorage().deleteAsync(profile);
        context.sendMessage(MessageType.INFO, Message.DATA_RESET.replace("<player>", profile.getName()));
    }

    @Command("add")
    public void onAdd(
            BukkitCommandContext context,
            @Arg("target") Profile profile,
            @Arg("statType") StatType data,
            @Arg("amount") int amount) {
        Stats stats = profile.getStats(data);
        stats.increase(amount);
        context.sendMessage(
                MessageType.INFO,
                Message.DATA_INCREASED
                        .replace("<player>", profile.getName())
                        .replace("<data>", Utilities.getFormattedName(data.name()))
                        .replace("<amount>", String.valueOf(amount)));

        Player target = Bukkit.getPlayer(profile.getUniqueId());
        if (target == null) {
            storageRegistry.getProfileStorage().saveAsync(profile);
        }
    }

    @Command("remove")
    public void onRemove(
            BukkitCommandContext context,
            @Arg("target") Profile profile,
            @Arg("statType") StatType data,
            @Arg("amount") int amount) {
        Stats stats = profile.getStats(data);
        stats.decrease(amount);
        context.sendMessage(
                MessageType.INFO,
                Message.DATA_DECREASED
                        .replace("<player>", profile.getName())
                        .replace("<data>", Utilities.getFormattedName(data.name()))
                        .replace("<amount>", String.valueOf(amount)));

        Player target = Bukkit.getPlayer(profile.getUniqueId());
        if (target == null) {
            storageRegistry.getProfileStorage().saveAsync(profile);
        }
    }

    @Command("set")
    public void onSet(
            BukkitCommandContext context,
            @Arg("target") Profile profile,
            @Arg("statType") StatType data,
            @Arg("amount") int amount) {
        Stats stats = profile.getStats(data);
        stats.setAmount(amount);
        context.sendMessage(
                MessageType.INFO,
                Message.DATA_SET
                        .replace("<player>", profile.getName())
                        .replace("<data>", Utilities.getFormattedName(data.name()))
                        .replace("<amount>", String.valueOf(amount)));

        Player target = Bukkit.getPlayer(profile.getUniqueId());
        if (target == null) {
            storageRegistry.getProfileStorage().saveAsync(profile);
        }
    }
}
