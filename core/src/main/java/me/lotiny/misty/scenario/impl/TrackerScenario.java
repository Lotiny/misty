package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import io.fairyproject.container.Autowired;
import io.fairyproject.mc.scheduler.MCSchedulers;
import io.fairyproject.scheduler.ScheduledTask;
import me.lotiny.misty.api.event.GracePeriodEndEvent;
import me.lotiny.misty.api.game.GameManager;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.utils.ItemStackUtils;
import me.lotiny.misty.utils.PaperAdventure;
import me.lotiny.misty.utils.PlayerUtils;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TrackerScenario extends Scenario {

    @Autowired
    private static GameManager gameManager;

    private ScheduledTask<?> task;

    @Override
    public String getName() {
        return "Tracker";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.COMPASS)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore(
                        "&7When PVP Enabled all players will receive a Tracker Compass",
                        "&7that track closest player location.")
                .build();
    }

    @EventHandler
    public void handlePvpEnabled(GracePeriodEndEvent event) {
        List<UUID> uuids = gameManager.getRegistry().getAlivePlayers();
        uuids.forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.getInventory().addItem(ItemStackUtils.of(XMaterial.COMPASS));
            }
        });

        if (task != null) {
            task.cancel();
        }
        task = MCSchedulers.getGlobalScheduler()
                .scheduleAtFixedRate(
                        () -> {
                            List<UUID> aliveUuids = gameManager.getRegistry().getAlivePlayers();
                            if (aliveUuids.isEmpty()) {
                                return;
                            }

                            List<Player> alivePlayers = new ArrayList<>(aliveUuids.size());
                            for (UUID uuid : aliveUuids) {
                                Player online = Bukkit.getPlayer(uuid);
                                if (online != null) {
                                    alivePlayers.add(online);
                                }
                            }

                            for (Player player : alivePlayers) {
                                ItemStack item = PlayerUtils.getItemInHand(player);
                                if (!XMaterial.COMPASS.isSimilar(item)) {
                                    continue;
                                }

                                Location location = player.getLocation();
                                World world = location.getWorld();
                                if (world == null) {
                                    continue;
                                }

                                Team playerTeam = UHCUtils.getTeam(player);
                                Player closest = null;
                                double closestDistSq = 1000.0 * 1000.0;

                                for (Player candidate : alivePlayers) {
                                    if (candidate == player) {
                                        continue;
                                    }
                                    if (playerTeam != null && playerTeam.isSame(UHCUtils.getTeam(candidate))) {
                                        continue;
                                    }
                                    Location candidateLoc = candidate.getLocation();
                                    if (candidateLoc.getWorld() != world) {
                                        continue;
                                    }
                                    double distSq = location.distanceSquared(candidateLoc);
                                    if (distSq < closestDistSq) {
                                        closestDistSq = distSq;
                                        closest = candidate;
                                    }
                                }

                                if (closest == null) {
                                    changeItemName(item, "&cFailed to find nearest player.");
                                } else {
                                    changeItemName(
                                            item,
                                            "&b" + closest.getName() + "&7: &f" + Math.round(Math.sqrt(closestDistSq))
                                                    + " Block(s)");
                                    player.setCompassTarget(closest.getLocation());
                                }
                            }
                        },
                        20L,
                        20L);
    }

    @Override
    public void onDisable() {
        if (task != null) {
            task.cancel();
        }
    }

    private void changeItemName(ItemStack stack, String name) {
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            PaperAdventure.setDisplayName(meta, LegacyAdventureUtil.fromLegacy(name, '&'));
            stack.setItemMeta(meta);
        }
    }
}
