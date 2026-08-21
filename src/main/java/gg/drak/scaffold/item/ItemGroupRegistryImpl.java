package gg.drak.scaffold.item;

import gg.drak.scaffold.api.ItemGroup;
import gg.drak.scaffold.api.registry.ItemGroupRegistry;
import org.bukkit.NamespacedKey;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default {@link ItemGroupRegistry}.
 */
public final class ItemGroupRegistryImpl implements ItemGroupRegistry {
    private final Map<NamespacedKey, ItemGroup> groups = new ConcurrentHashMap<>();

    @Override
    public void register(ItemGroup group) {
        if (group != null) {
            this.groups.put(group.getKey(), group);
        }
    }

    @Override
    public Optional<ItemGroup> get(NamespacedKey key) {
        if (key == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.groups.get(key));
    }

    @Override
    public Collection<ItemGroup> all() {
        ArrayList<ItemGroup> list = new ArrayList<>(this.groups.values());
        list.sort(Comparator.comparingInt(ItemGroup::getTier).thenComparing(group -> group.getKey().getKey()));
        return list;
    }
}
