package me.lotiny.misty.customitem;

import com.cryptomorin.xseries.XMaterial;
import io.fairyproject.bootstrap.bukkit.BukkitPlugin;
import io.fairyproject.util.ConditionUtils;
import lombok.RequiredArgsConstructor;
import me.lotiny.misty.api.customitem.CustomItem;
import me.lotiny.misty.api.customitem.CustomItemRecipeCreator;
import me.lotiny.misty.api.customitem.CustomItemRegistry;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class CustomItemRecipeCreatorImpl implements CustomItemRecipeCreator {

    private final CustomItemRegistry customItemRegistry;
    private final CustomItem customItem;
    private final AtomicInteger recipeCounter = new AtomicInteger(0);

    @Override
    public Recipe createShaped(String shape, Map<Character, Object> ingredients) {
        if (shape.length() != 9) {
            throw new IllegalArgumentException("Invalid shape length: " + customItem.getId());
        }

        return shaped(generateNamespace(), customItemRegistry.createResult(customItem), shape, ingredients);
    }

    @Override
    public Recipe createShapeless(Map<Object, Integer> ingredients) {
        ShapelessRecipe recipe = new ShapelessRecipe(
                new NamespacedKey(BukkitPlugin.INSTANCE, generateNamespace()),
                customItemRegistry.createResult(customItem));

        ingredients.forEach((ingredient, count) -> {
            RecipeChoice choice = toChoice(ingredient);
            for (int i = 0; i < count; i++) {
                recipe.addIngredient(choice);
            }
        });

        return recipe;
    }

    public static ShapedRecipe shaped(
            String namespace, ItemStack result, String shape, Map<Character, Object> ingredients) {
        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(BukkitPlugin.INSTANCE, namespace), result);
        recipe.shape(shape.substring(0, 3), shape.substring(3, 6), shape.substring(6));
        ingredients.forEach((key, ingredient) -> recipe.setIngredient(key, toChoice(ingredient)));
        return recipe;
    }

    private static RecipeChoice toChoice(Object ingredient) {
        ItemStack item = switch (ingredient) {
            case XMaterial xMat -> {
                ItemStack parsed = xMat.parseItem();
                ConditionUtils.notNull(parsed, "Material '" + xMat + "' could not be parsed into an item.");
                yield parsed;
            }
            case ItemStack itemStack -> itemStack.clone();
            case Material material -> new ItemStack(material);
            case null -> throw new IllegalArgumentException("Ingredient object cannot be null.");
            default ->
                throw new IllegalArgumentException(
                        "Unsupported ingredient type: " + ingredient.getClass().getName());
        };

        return createExactChoice(item);
    }

    private static RecipeChoice createExactChoice(ItemStack item) {
        try {
            return RecipeChoice.exactChoice(item);
        } catch (NoSuchMethodError e) {
            try {
                return RecipeChoice.ExactChoice.class
                        .getConstructor(ItemStack.class)
                        .newInstance(item);
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException("Failed to create RecipeChoice.ExactChoice", ex);
            }
        }
    }

    private String generateNamespace() {
        int count = recipeCounter.getAndIncrement();
        return count == 0 ? customItem.getId() : customItem.getId() + "-" + count;
    }
}
