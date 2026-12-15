package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.events.player.PlayerDamageByPlayerEvent;
import io.fairyproject.bukkit.events.player.PlayerDamageEvent;
import io.fairyproject.bukkit.metadata.Metadata;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import io.fairyproject.metadata.MetadataKey;
import me.lotiny.misty.api.scenario.Scenario;
import me.lotiny.misty.utils.Message;
import me.lotiny.misty.utils.cooldown.PlayerCooldown;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public class NoCleanScenario extends Scenario {

    public static MetadataKey<PlayerCooldown> NO_CLEAN_KEY =
            MetadataKey.create("misty:no-clean-key", PlayerCooldown.class);

    private PlayerCooldown noCleanCooldown;

    @Override
    public void onEnable() {
        if (noCleanCooldown == null) {
            noCleanCooldown = new PlayerCooldown(20_000L);
            noCleanCooldown.removalListener(player -> {
                player.sendRichMessage(Message.NO_CLEAN_EXPIRED);
                Metadata.provideForPlayer(player).remove(NO_CLEAN_KEY);
            });
        }
    }

    @Override
    public String getName() {
        return "No Clean";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.DIAMOND_SWORD)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore("&7When you get a kill you will take no damage for 20 seconds.")
                .build();
    }

    @EventHandler
    public void handlePlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null) {
            if (noCleanCooldown == null) {
                onEnable();
            }
            noCleanCooldown.addCooldown(killer);
            Metadata.provideForPlayer(killer).put(NO_CLEAN_KEY, noCleanCooldown);
            killer.sendRichMessage(Message.NO_CLEAN_APPLIED);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamage(PlayerDamageEvent event) {
        Player player = event.getPlayer();
        PlayerCooldown cooldown = Metadata.provideForPlayer(player).getOrNull(NO_CLEAN_KEY);
        if (cooldown != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamageByPlayer(PlayerDamageByPlayerEvent event) {
        Player damager = event.getDamager();
        Player damaged = event.getPlayer();

        PlayerCooldown damagedCooldown = Metadata.provideForPlayer(damaged).getOrNull(NO_CLEAN_KEY);
        if (damagedCooldown != null) {
            event.setCancelled(true);
            damager.sendRichMessage(Message.NO_CLEAN_PROTECTED);
            return;
        }

        PlayerCooldown damagerCooldown = Metadata.provideForPlayer(damager).getOrNull(NO_CLEAN_KEY);
        if (damagerCooldown != null) {
            damagerCooldown.removeCooldown(damager);
            Metadata.provideForPlayer(damager).remove(NO_CLEAN_KEY);
            damager.sendRichMessage(Message.NO_CLEAN_EXPIRED);
        }
    }
}
