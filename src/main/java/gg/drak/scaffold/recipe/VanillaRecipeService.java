package gg.drak.scaffold.recipe;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.ScaffoldKeys;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Registers {@code minecraft}-type Scaffold recipes on the vanilla crafting table
 * so bootstrap machines are not locked behind themselves.
 */
public final class VanillaRecipeService {
    private final List<NamespacedKey> registered = new ArrayList<>();

    public void registerAll() {
        this.unregisterAll();
        for (ScaffoldRecipe recipe : Scaffold.getApi().recipes().byType("minecraft")) {
            this.register(recipe);
        }
        for (ScaffoldRecipe recipe : Scaffold.getApi().recipes().byType("vanilla")) {
            this.register(recipe);
        }
    }

    public void unregisterAll() {
        for (NamespacedKey key : this.registered) {
            Bukkit.removeRecipe(key);
        }
        this.registered.clear();
    }

    private void register(ScaffoldRecipe recipe) {
        ItemStack result = resultStack(recipe);
        if (result == null) {
            Scaffold.getInstance().logWarning("Skipped vanilla recipe " + recipe.id() + ": unknown result");
            return;
        }
        NamespacedKey key = new NamespacedKey(Scaffold.getInstance(), "minecraft_" + recipe.id());
        ShapelessRecipe bukkit = new ShapelessRecipe(key, result);
        for (String token : recipe.ingredients()) {
            RecipeChoice choice = choice(token);
            if (choice == null) {
                Scaffold.getInstance().logWarning("Skipped vanilla recipe " + recipe.id() + ": unknown ingredient " + token);
                return;
            }
            bukkit.addIngredient(choice);
        }
        Bukkit.removeRecipe(key);
        if (Bukkit.addRecipe(bukkit)) {
            this.registered.add(key);
        } else {
            Scaffold.getInstance().logWarning("Could not add vanilla recipe " + recipe.id());
        }
    }

    private static ItemStack resultStack(ScaffoldRecipe recipe) {
        ScaffoldItem item = Scaffold.getApi().items().get(recipe.result()).orElse(null);
        if (item == null) {
            return null;
        }
        ItemStack stack = item.createItem();
        stack.setAmount(Math.max(1, recipe.resultAmount()));
        return stack;
    }

    private static RecipeChoice choice(String token) {
        ScaffoldItem custom = Scaffold.getApi().items().get(token).orElse(null);
        if (custom != null) {
            return new RecipeChoice.ExactChoice(custom.createItem());
        }
        NamespacedKey key = ScaffoldKeys.of(token);
        if (key != null) {
            custom = Scaffold.getApi().items().get(key).orElse(null);
            if (custom != null) {
                return new RecipeChoice.ExactChoice(custom.createItem());
            }
        }
        try {
            return new RecipeChoice.MaterialChoice(Material.valueOf(token.toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
