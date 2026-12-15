package me.lotiny.misty.game.listeners;

import io.fairyproject.bukkit.player.movement.MovementListener;
import io.fairyproject.container.InjectableComponent;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.game.GameState;
import me.lotiny.misty.api.game.registry.GameRegistry;
import me.lotiny.misty.utils.Permission;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@InjectableComponent
@RequiredArgsConstructor
public class PlayerMoveListener implements MovementListener {

    private final GameManager gameManager;

    @Override
    public void handleUpdateLocation(Player player, Location from, Location to) {
        if (from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        GameRegistry registry = gameManager.getRegistry();
        if (registry.getState() != GameState.INGAME) {
            return;
        }

        if (Math.abs(to.getBlockX()) <= 100 && Math.abs(to.getBlockZ()) <= 100) {
            return;
        }

        if (!UHCUtils.isAlive(player.getUniqueId()) && !player.hasPermission(Permission.SPECTATE_BYPASS)) {
            player.teleport(from);
            player.sendRichMessage("<red>You may only spectate within a 100x100 blocks area!");
        }
    }
}
