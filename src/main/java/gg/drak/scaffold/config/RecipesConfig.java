package gg.drak.scaffold.config;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.storage.resources.flat.simple.SimpleConfiguration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Collections;
import java.util.Set;

/**
 * Recipe overrides from {@code recipes.yml}.
 */
public final class RecipesConfig extends SimpleConfiguration {
    public RecipesConfig() {
        super("recipes.yml", Scaffold.getInstance(), true);
    }

    @Override
    public void init() {
        reloadResource();
    }

    public FileConfiguration yaml() {
        reloadResource();
        File file = new File(Scaffold.getInstance().getDataFolder(), "recipes.yml");
        if (!file.exists()) {
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    public Set<String> recipeIds() {
        ConfigurationSection section = yaml().getConfigurationSection("recipes");
        return section == null ? Collections.emptySet() : section.getKeys(false);
    }
}
