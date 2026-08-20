package gg.drak.scaffold.api.registry;

import gg.drak.scaffold.recipe.ScaffoldRecipe;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.List;

/**
 * Recipes keyed by type (shaped, grindstone, electric_processor, …).
 */
public interface RecipeRegistry {
    /**
     * @param recipe a recipe to register
     */
    void register(ScaffoldRecipe recipe);

    /**
     * @param type recipe type id such as {@code shaped}
     * @return recipes of that type
     */
    List<ScaffoldRecipe> byType(String type);

    /**
     * @param result output item key
     * @return recipes that produce this item
     */
    List<ScaffoldRecipe> byResult(NamespacedKey result);

    /**
     * @return every recipe
     */
    Collection<ScaffoldRecipe> all();
}
