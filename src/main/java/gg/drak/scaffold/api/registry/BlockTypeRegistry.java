package gg.drak.scaffold.api.registry;

import gg.drak.scaffold.api.ScaffoldItem;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.Optional;

/**
 * Placeable custom block types. Every block type is also a {@link ScaffoldItem}.
 */
public interface BlockTypeRegistry {
    /**
     * Marks an item as a tracked world block.
     *
     * @param item the block item
     */
    void register(ScaffoldItem item);

    /**
     * @param key block item key
     * @return the type if registered
     */
    Optional<ScaffoldItem> get(NamespacedKey key);

    /**
     * @return all block types
     */
    Collection<ScaffoldItem> all();
}
