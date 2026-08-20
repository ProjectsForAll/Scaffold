package gg.drak.scaffold.config;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.storage.resources.flat.simple.SimpleConfiguration;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.Collections;
import java.util.List;

/**
 * Enable flags, names, and lore from {@code items.yml} and {@code machines.yml}.
 */
public final class ContentConfig extends SimpleConfiguration {
    private final String fileName;

    public ContentConfig(String fileName) {
        super(fileName, Scaffold.getInstance(), true);
        this.fileName = fileName;
    }

    @Override
    public void init() {
        reloadResource();
    }

    public FileConfiguration yaml() {
        reloadResource();
        File file = new File(Scaffold.getInstance().getDataFolder(), this.fileName);
        if (!file.exists()) {
            return new YamlConfiguration();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    public boolean isEnabled(String id, boolean def) {
        FileConfiguration yaml = yaml();
        if (!yaml.contains("items." + id + ".enabled") && !yaml.contains("machines." + id + ".enabled")) {
            return def;
        }
        if (yaml.contains("items." + id + ".enabled")) {
            return yaml.getBoolean("items." + id + ".enabled", def);
        }
        return yaml.getBoolean("machines." + id + ".enabled", def);
    }

    public String getName(String id, String def) {
        FileConfiguration yaml = yaml();
        String fromItems = yaml.getString("items." + id + ".name");
        if (fromItems != null) {
            return fromItems;
        }
        String fromMachines = yaml.getString("machines." + id + ".name");
        return fromMachines == null ? def : fromMachines;
    }

    public List<String> getLore(String id, List<String> def) {
        FileConfiguration yaml = yaml();
        List<String> fromItems = yaml.getStringList("items." + id + ".lore");
        if (!fromItems.isEmpty()) {
            return fromItems;
        }
        List<String> fromMachines = yaml.getStringList("machines." + id + ".lore");
        return fromMachines.isEmpty() ? (def == null ? Collections.emptyList() : def) : fromMachines;
    }
}
