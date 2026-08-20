package gg.drak.scaffold.content;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldAPI;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.recipe.ScaffoldRecipe;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

/**
 * Applies {@code recipes.yml} entries on top of Java defaults.
 */
public final class RecipeYamlLoader {
    private RecipeYamlLoader() {
    }

    public static void load(ScaffoldAPI api) {
        FileConfiguration yaml = Scaffold.getRecipesConfig().yaml();
        ConfigurationSection root = yaml.getConfigurationSection("recipes");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null || !section.getBoolean("enabled", true)) {
                continue;
            }
            String type = section.getString("type", "shaped");
            String result = section.getString("result");
            if (result == null) {
                continue;
            }
            int amount = section.getInt("amount", 1);
            int energy = section.getInt("energy", 0);
            int time = section.getInt("time", 20);
            List<String> ingredients = section.getStringList("ingredients");
            api.recipes().register(new ScaffoldRecipe(
                    id,
                    type,
                    ScaffoldKeys.of(result),
                    amount,
                    ingredients,
                    energy,
                    time
            ));
        }
    }
}
