package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import io.fairyproject.container.Autowired;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.api.team.Team;
import me.lotiny.misty.api.team.TeamManager;
import me.lotiny.misty.scenario.annotations.IncompatibleWith;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.UHCUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;

@IncompatibleWith(RedVsBlueScenario.class)
public class LoveAtFirstSightScenario extends Scenario {

    @Autowired
    private static TeamManager teamManager;

    @Override
    public String getName() {
        return "Love At First Sight";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.ROSE_BUSH)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore("&7The first person you right-click to will be your teammate!")
                .build();
    }

    @EventHandler
    public void handlePlayerTeamUp(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Player target) {
            Player player = event.getPlayer();

            Team playerTeam = UHCUtils.getTeam(player);
            Team targetTeam = UHCUtils.getTeam(target);

            if (!UHCUtils.isAlive(player.getUniqueId())
                    || !UHCUtils.isAlive(target.getUniqueId())
                    || playerTeam.getMembers(false).size() == 2) return;

            if (targetTeam.getMembers(false).size() == 2) {
                player.sendRichMessage(Message.LOVE_AT_FIRST_SIGHT_ALREADY_HAVE_TEAM);
                return;
            }

            teamManager.getTeams().remove(targetTeam.getId());
            playerTeam.addMember(target);
            player.sendRichMessage(Message.LOVE_AT_FIRST_SIGHT_TEAM_WITH.replace("<player>", target.getName()));
            target.sendRichMessage(Message.LOVE_AT_FIRST_SIGHT_TEAM_WITH.replace("<player>", player.getName()));
        }
    }
}
