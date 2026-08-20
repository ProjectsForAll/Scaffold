package gg.drak.scaffold.recipe;

import gg.drak.scaffold.api.registry.RecipeRegistry;
import org.bukkit.NamespacedKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Default {@link RecipeRegistry}.
 */
public final class RecipeRegistryImpl implements RecipeRegistry {
    private final List<ScaffoldRecipe> recipes = new CopyOnWriteArrayList<>();
    private final Map<String, List<ScaffoldRecipe>> byType = new ConcurrentHashMap<>();

    @Override
    public void register(ScaffoldRecipe recipe) {
        if (recipe == null) {
            return;
        }
        this.recipes.add(recipe);
        this.byType.computeIfAbsent(recipe.type(), key -> new CopyOnWriteArrayList<>()).add(recipe);
    }

    @Override
    public List<ScaffoldRecipe> byType(String type) {
        return this.byType.getOrDefault(type, List.of());
    }

    @Override
    public List<ScaffoldRecipe> byResult(NamespacedKey result) {
        List<ScaffoldRecipe> list = new ArrayList<>();
        for (ScaffoldRecipe recipe : this.recipes) {
            if (recipe.result().equals(result)) {
                list.add(recipe);
            }
        }
        return list;
    }

    @Override
    public Collection<ScaffoldRecipe> all() {
        return this.recipes;
    }
}
