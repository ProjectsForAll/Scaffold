package gg.drak.scaffold.recipe;

import org.bukkit.NamespacedKey;

import java.util.ArrayList;
import java.util.List;

/**
 * A processing or crafting recipe.
 */
public final class ScaffoldRecipe {
    private final String id;
    private final String type;
    private final NamespacedKey result;
    private final int resultAmount;
    private final List<String> ingredients;
    private final int energyCost;
    private final int time;

    public ScaffoldRecipe(String id, String type, NamespacedKey result, int resultAmount, List<String> ingredients, int energyCost, int time) {
        this.id = id;
        this.type = type;
        this.result = result;
        this.resultAmount = resultAmount;
        this.ingredients = ingredients == null ? List.of() : new ArrayList<>(ingredients);
        this.energyCost = energyCost;
        this.time = time;
    }

    public String id() {
        return this.id;
    }

    public String type() {
        return this.type;
    }

    public NamespacedKey result() {
        return this.result;
    }

    public int resultAmount() {
        return this.resultAmount;
    }

    public List<String> ingredients() {
        return this.ingredients;
    }

    public int energyCost() {
        return this.energyCost;
    }

    public int time() {
        return this.time;
    }
}
