package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.annotation.Arg;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.profile.Profile;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.provider.menus.user.StatsMenu;

@InjectableComponent
@RequiredArgsConstructor
@Command({"stats", "elo"})
public class StatCommand extends AbstractCommand {

    @Command("#")
    public void onCommand(BukkitCommandContext context, @Arg(value = "target", defaultValue = "self") Profile profile) {
        mustBePlayer(context, player -> new StatsMenu(profile).open(player));
    }
}
