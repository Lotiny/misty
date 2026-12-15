package me.lotiny.misty.utils;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bukkit.util.LegacyAdventureUtil;
import io.fairyproject.bukkit.util.items.ItemBuilder;
import io.fairyproject.container.DependsOn;
import io.fairyproject.container.InjectableComponent;
import io.fairyproject.container.PostInitialize;
import io.fairyproject.util.ConditionUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import me.lotiny.misty.config.Config;
import me.lotiny.misty.config.ConfigManager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.potion.PotionEffect;

import java.util.List;

@DependsOn(ConfigManager.class)
@InjectableComponent
public class GoldenHead {

    private static ItemStack cachedItem;

    public static ItemStack getItem() {
        return cachedItem.clone();
    }

    public static boolean isGoldenHead(ItemStack item) {
        return item != null && cachedItem != null && cachedItem.isSimilar(item);
    }

    @PostInitialize
    public void onPostInit() {
        var config = Config.getMainConfig().getHealing().getGoldenHead();
        XMaterial material = config.getMaterial();

        ItemBuilder builder;
        if (material == XMaterial.PLAYER_HEAD && config.getSkinUrl() != null) {
            builder = ItemBuilder.of(Utilities.createSkull(config.getSkinUrl()));
        } else {
            builder = ItemBuilder.of(material);
        }

        ItemStack tempItem =
                builder.name(LegacyAdventureUtil.decode(config.getName())).build();

        ConditionUtils.notNull(tempItem, "Failed to create a GoldenHead");

        applyConsumable(tempItem, config.getTime(), config.getPotionEffects());

        cachedItem = tempItem;
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void applyConsumable(ItemStack item, float time, List<PotionEffect> effects) {
        item.editMeta(meta -> {
            if (!meta.hasFood()) {
                FoodComponent food = meta.getFood();
                food.setCanAlwaysEat(true);
                food.setNutrition(4);
                food.setSaturation(9.6F);
                meta.setFood(food);
            }
        });

        item.setData(
                DataComponentTypes.CONSUMABLE,
                Consumable.consumable()
                        .consumeSeconds(time)
                        .animation(ItemUseAnimation.EAT)
                        .hasConsumeParticles(true)
                        .addEffect(ConsumeEffect.applyStatusEffects(effects, 1))
                        .build());
    }
}
