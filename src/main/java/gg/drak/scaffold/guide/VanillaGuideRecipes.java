package gg.drak.scaffold.guide;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.CampfireRecipe;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.SmokingRecipe;
import org.bukkit.inventory.StonecuttingRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Vanilla Bukkit recipes shown in the guide (crafting, cooking, stonecutting).
 */
public final class VanillaGuideRecipes {
    public record Slot(ItemStack stack, String bound) {
    }

    public record Page(String type, int resultAmount, Slot[] grid) {
        public Page {
            grid = grid == null ? new Slot[9] : grid;
        }
    }

    private VanillaGuideRecipes() {
    }

    public static List<Page> of(Material material) {
        List<Page> pages = new ArrayList<>();
        if (material == null || material.isAir()) {
            return pages;
        }
        for (Recipe recipe : Bukkit.getRecipesFor(new ItemStack(material))) {
            if (recipe.getResult() == null || recipe.getResult().getType() != material) {
                continue;
            }
            Page page = convert(recipe);
            if (page != null) {
                pages.add(page);
            }
        }
        return pages;
    }

    public static Slot slotForToken(String token) {
        ScaffoldItem custom = Scaffold.getApi().items().get(token).orElse(null);
        if (custom != null) {
            return new Slot(custom.createItem(), "recipe:" + custom.getKey().getKey());
        }
        try {
            Material material = Material.valueOf(token.toUpperCase(Locale.ROOT));
            if (!material.isAir()) {
                return new Slot(new ItemStack(material), "vanilla:" + material.name());
            }
        } catch (IllegalArgumentException ignored) {
            // Unknown token.
        }
        return new Slot(new ItemStack(Material.BARRIER), null);
    }

    private static Page convert(Recipe recipe) {
        if (recipe instanceof ShapedRecipe shaped) {
            return new Page("minecraft", recipe.getResult().getAmount(), shapedGrid(shaped));
        }
        if (recipe instanceof ShapelessRecipe shapeless) {
            return new Page("minecraft", recipe.getResult().getAmount(), shapelessGrid(shapeless.getChoiceList()));
        }
        if (recipe instanceof CookingRecipe<?> cooking) {
            String type = "furnace";
            if (cooking instanceof BlastingRecipe) {
                type = "blasting";
            } else if (cooking instanceof SmokingRecipe) {
                type = "smoking";
            } else if (cooking instanceof CampfireRecipe) {
                type = "campfire";
            }
            Slot[] grid = emptyGrid();
            grid[4] = fromChoice(cooking.getInputChoice());
            return new Page(type, recipe.getResult().getAmount(), grid);
        }
        if (recipe instanceof StonecuttingRecipe cutting) {
            Slot[] grid = emptyGrid();
            grid[4] = fromChoice(cutting.getInputChoice());
            return new Page("stonecutting", recipe.getResult().getAmount(), grid);
        }
        return null;
    }

    private static Slot[] shapedGrid(ShapedRecipe recipe) {
        Slot[] grid = emptyGrid();
        Map<Character, RecipeChoice> choices = recipe.getChoiceMap();
        String[] shape = recipe.getShape();
        for (int row = 0; row < shape.length && row < 3; row++) {
            String line = shape[row];
            for (int col = 0; col < line.length() && col < 3; col++) {
                char key = line.charAt(col);
                if (key == ' ') {
                    continue;
                }
                grid[row * 3 + col] = fromChoice(choices.get(key));
            }
        }
        return grid;
    }

    private static Slot[] shapelessGrid(List<RecipeChoice> choices) {
        Slot[] grid = emptyGrid();
        int index = 0;
        for (RecipeChoice choice : choices) {
            if (index >= 9) {
                break;
            }
            Slot slot = fromChoice(choice);
            if (slot != null) {
                grid[index++] = slot;
            }
        }
        return grid;
    }

    private static Slot[] emptyGrid() {
        return new Slot[9];
    }

    private static Slot fromChoice(RecipeChoice choice) {
        if (choice == null) {
            return null;
        }
        if (choice instanceof RecipeChoice.ExactChoice exact) {
            ItemStack stack = exact.getItemStack();
            if (stack == null || stack.getType().isAir()) {
                return null;
            }
            ScaffoldItem custom = Scaffold.getApi().items().fromItem(stack).orElse(null);
            String bound = custom != null
                    ? "recipe:" + custom.getKey().getKey()
                    : "vanilla:" + stack.getType().name();
            return new Slot(stack.clone(), bound);
        }
        if (choice instanceof RecipeChoice.MaterialChoice materials) {
            List<Material> options = materials.getChoices();
            if (options == null || options.isEmpty()) {
                return null;
            }
            Material material = options.get(0);
            if (material == null || material.isAir()) {
                return null;
            }
            return new Slot(new ItemStack(material), "vanilla:" + material.name());
        }
        return null;
    }
}
