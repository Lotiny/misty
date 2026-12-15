package me.lotiny.misty.utils;

import com.cryptomorin.xseries.XMaterial;
import com.cryptomorin.xseries.XPotion;
import io.fairyproject.util.ConditionUtils;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Contract;

import java.util.List;

@UtilityClass
public class ItemStackUtils {

    public ItemStack of(XMaterial xMaterial) {
        return of(xMaterial, 1);
    }

    public ItemStack of(XMaterial xMaterial, int amount) {
        ConditionUtils.notNull(xMaterial.get(), "Material '" + xMaterial + "' not found");
        return new ItemStack(xMaterial.get(), amount);
    }

    public ItemStack of(Block block) {
        return of(block, 1);
    }

    public ItemStack of(Block block, int amount) {
        return new ItemStack(block.getType(), amount);
    }

    @Contract("null -> true")
    public boolean isNull(ItemStack item) {
        return item == null || XMaterial.AIR.isSimilar(item) || item.getAmount() < 1;
    }

    public boolean isSimilar(ItemStack item1, ItemStack item2) {
        XMaterial xMat = XMaterial.matchXMaterial(item1);
        if (xMat != XMaterial.POTION) {
            return xMat.isSimilar(item2);
        }

        XPotion xPotion1 = getPotionEffect(item1);
        XPotion xPotion2 = getPotionEffect(item2);
        if (xPotion1 == null || xPotion2 == null) {
            return false;
        }

        return xPotion1 == xPotion2;
    }

    public XPotion getPotionEffect(ItemStack item) {
        if (!(item.getItemMeta() instanceof PotionMeta meta)) return null;

        PotionType type = meta.getBasePotionType();
        return type != null ? XPotion.of(type) : null;
    }

    public ItemStack fromRecipeChoice(RecipeChoice choice) {
        if (choice instanceof RecipeChoice.ExactChoice exact) {
            List<ItemStack> choices = exact.getChoices();
            return choices.isEmpty() ? null : choices.getFirst().clone();
        }
        if (choice instanceof RecipeChoice.MaterialChoice material) {
            List<Material> choices = material.getChoices();
            return choices.isEmpty() ? null : ItemStack.of(choices.getFirst());
        }
        if (choice instanceof RecipeChoice.ItemTypeChoice itemType) {
            return itemType.itemTypes().resolve(RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM)).stream()
                    .findFirst()
                    .map(ItemType::createItemStack)
                    .orElse(null);
        }
        return null;
    }
}
