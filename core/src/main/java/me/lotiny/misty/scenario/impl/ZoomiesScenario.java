package me.lotiny.misty.scenario.impl;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import me.lotiny.misty.api.scenario.Scenario;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ZoomiesScenario extends Scenario {

    private static final PotionEffect SPEED_EFFECT =
            new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2, true, true);

    @Override
    public String getName() {
        return "Zoomies";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(XMaterial.ZOMBIE_HEAD)
                .name(LegacyAdventureUtil.decode("<#74D2ED>" + getName()))
                .lore("&7All mobs will spawn with Speed III effect.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleMobSpawn(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof Monster monster) {
            monster.addPotionEffect(SPEED_EFFECT);
        }
    }
}
