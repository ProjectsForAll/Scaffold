package gg.drak.scaffold.item;

import gg.drak.scaffold.api.ItemGroup;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;

/**
 * Default guide group.
 */
public final class SimpleItemGroup implements ItemGroup {
    private final NamespacedKey key;
    private final String title;
    private final Material icon;
    private final int tier;

    public SimpleItemGroup(NamespacedKey key, String title, Material icon, int tier) {
        this.key = key;
        this.title = title;
        this.icon = icon;
        this.tier = tier;
    }

    @Override
    public NamespacedKey getKey() {
        return this.key;
    }

    @Override
    public String getTitle() {
        return this.title;
    }

    @Override
    public Material getIcon() {
        return this.icon;
    }

    @Override
    public int getTier() {
        return this.tier;
    }
}
