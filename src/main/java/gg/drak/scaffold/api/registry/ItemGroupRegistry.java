package gg.drak.scaffold.api.registry;

import gg.drak.scaffold.api.ItemGroup;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.Optional;

/**
 * Guide categories.
 */
public interface ItemGroupRegistry {
    /**
     * @param group the group
     */
    void register(ItemGroup group);

    /**
     * @param key group key
     * @return the group
     */
    Optional<ItemGroup> get(NamespacedKey key);

    /**
     * @return groups sorted by tier
     */
    Collection<ItemGroup> all();
}
