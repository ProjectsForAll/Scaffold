package gg.drak.scaffold.item;

import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.api.registry.ItemRegistry;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default {@link ItemRegistry}.
 */
public final class ItemRegistryImpl implements ItemRegistry {
    private final Map<NamespacedKey, ScaffoldItem> items = new ConcurrentHashMap<>();

    @Override
    public void register(ScaffoldItem item) {
        if (item == null || !item.isEnabled()) {
            return;
        }
        this.items.put(item.getKey(), item);
    }

    @Override
    public Optional<ScaffoldItem> get(NamespacedKey key) {
        if (key == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.items.get(key));
    }

    @Override
    public Optional<ScaffoldItem> get(String id) {
        NamespacedKey key = ScaffoldKeys.of(id);
        if (key == null) {
            return Optional.empty();
        }
        return this.get(key);
    }

    @Override
    public Optional<ScaffoldItem> fromItem(ItemStack stack) {
        String id = ScaffoldKeys.readId(stack);
        if (id == null) {
            return Optional.empty();
        }
        return this.get(id);
    }

    @Override
    public Collection<ScaffoldItem> all() {
        return this.items.values();
    }
}
