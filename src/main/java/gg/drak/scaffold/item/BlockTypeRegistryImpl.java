package gg.drak.scaffold.item;

import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.api.registry.BlockTypeRegistry;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default {@link BlockTypeRegistry}.
 */
public final class BlockTypeRegistryImpl implements BlockTypeRegistry {
    private final Map<NamespacedKey, ScaffoldItem> blocks = new ConcurrentHashMap<>();

    @Override
    public void register(ScaffoldItem item) {
        if (item == null || !item.isEnabled() || !item.isBlock()) {
            return;
        }
        this.blocks.put(item.getKey(), item);
    }

    @Override
    public Optional<ScaffoldItem> get(NamespacedKey key) {
        return Optional.ofNullable(this.blocks.get(key));
    }

    @Override
    public Collection<ScaffoldItem> all() {
        return this.blocks.values();
    }
}
