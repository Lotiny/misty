package me.lotiny.misty.command.impl;

import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.bukkit.metadata.Metadata;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.GameState;
import me.lotiny.misty.api.profile.stats.Stats;
import me.lotiny.misty.command.AbstractCommand;
import me.lotiny.misty.utils.KeyEx;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.Bukkit;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@InjectableComponent
@RequiredArgsConstructor
@Command({"kt", "killtop", "tk", "topkill"})
public class KillTopCommand extends AbstractCommand {

    private final GameManager gameManager;

    @Command("#")
    public void onCommand(BukkitCommandContext context) {
        mustBePlayer(context, player -> {
            GameState gameState = gameManager.getRegistry().getState();

            if (gameState == GameState.LOBBY || gameState == GameState.SCATTERING) {
                player.sendRichMessage(Message.WRONG_STATE);
                return;
            }

            player.sendRichMessage(Message.CHAT_BAR);
            player.sendRichMessage("<#607B89>Top 10 Kills: ");
            player.sendRichMessage(" ");

            Collection<UUID> uuids = gameManager.getRegistry().getPlayers().keySet();
            List<UUID> topTen = uuids.stream()
                    .map(uuid -> new AbstractMap.SimpleEntry<>(uuid, this.getGameKills(uuid)))
                    .filter(entry -> entry.getValue() > 0)
                    .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed())
                    .limit(10)
                    .map(Map.Entry::getKey)
                    .toList();

            for (UUID uuid : topTen) {
                int kills = this.getGameKills(uuid);
                String name = Bukkit.getOfflinePlayer(uuid).getName();
                String message = "<gray>- " + (UHCUtils.isAlive(uuid) ? "<green>" : "<red>") + name
                        + "<gray>: <#74D2ED>" + kills + " Kills";
                player.sendRichMessage(message);
            }

            player.sendRichMessage(Message.CHAT_BAR);
        });
    }

    private int getGameKills(UUID uuid) {
        return Metadata.provideForPlayer(uuid)
                .getOrDefault(KeyEx.GAME_KILLS_KEY, new Stats())
                .getAmount();
    }
}
