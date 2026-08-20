package gg.drak.scaffold.api;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * A registered custom item. Addons obtain instances from {@link gg.drak.scaffold.api.registry.ItemRegistry}.
 */
public interface ScaffoldItem {
    /**
     * @return unique key, typically {@code scaffold:<id>}
     */
    NamespacedKey getKey();

    /**
     * @return guide group this item belongs to
     */
    NamespacedKey getGroup();

    /**
     * @return vanilla material used as the base item/block
     */
    Material getMaterial();

    /**
     * @return display name with color codes
     */
    String getDisplayName();

    /**
     * @return lore lines with color codes
     */
    List<String> getLore();

    /**
     * @return whether operators enabled this item in {@code items.yml}
     */
    boolean isEnabled();

    /**
     * @return a fresh item stack tagged with this item's id
     */
    ItemStack createItem();

    /**
     * @return whether placing this item creates a tracked custom block
     */
    boolean isBlock();

    /**
     * @return research required to use this item, or {@code null}
     */
    NamespacedKey getResearch();
}
