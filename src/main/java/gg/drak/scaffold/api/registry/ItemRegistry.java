package gg.drak.scaffold.api.registry;

import gg.drak.scaffold.api.ScaffoldItem;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Optional;

/**
 * Lookup and registration for custom items.
 */
public interface ItemRegistry {
    /**
     * Registers an item. Disabled items in {@code items.yml} are skipped.
     *
     * @param item the item
     */
    void register(ScaffoldItem item);

    /**
     * @param key item key
     * @return the item if registered and enabled
     */
    Optional<ScaffoldItem> get(NamespacedKey key);

    /**
     * @param id path of {@code scaffold:<id>} or a full key string
     * @return the item if present
     */
    Optional<ScaffoldItem> get(String id);

    /**
     * @param stack a stack that may be a Scaffold item
     * @return the matching item
     */
    Optional<ScaffoldItem> fromItem(ItemStack stack);

    /**
     * @return all enabled items
     */
    Collection<ScaffoldItem> all();
}
