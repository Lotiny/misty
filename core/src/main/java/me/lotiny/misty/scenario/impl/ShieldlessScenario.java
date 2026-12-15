package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ShieldlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Shieldless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.SHIELD)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore("&7Shield cannot be used.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (XMaterial.SHIELD.isSimilar(PlayerUtils.getItemInHand(player))) {
            PlayerUtils.setItemInHand(player, null);
        }

        if (XMaterial.SHIELD.isSimilar(PlayerUtils.getItemInOffHand(player))) {
            PlayerUtils.setItemInOffHand(player, null);
        }
    }
}
