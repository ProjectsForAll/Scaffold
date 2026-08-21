package gg.drak.scaffold.machine;

import gg.drak.scaffold.api.registry.MachineTypeRegistry;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default {@link MachineTypeRegistry}.
 */
public final class MachineTypeRegistryImpl implements MachineTypeRegistry {
    private final Map<NamespacedKey, MachineDefinition> machines = new ConcurrentHashMap<>();

    @Override
    public void register(MachineDefinition definition) {
        if (definition != null) {
            this.machines.put(definition.itemKey(), definition);
        }
    }

    @Override
    public Optional<MachineDefinition> get(NamespacedKey key) {
        if (key == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.machines.get(key));
    }

    @Override
    public Collection<MachineDefinition> all() {
        return this.machines.values();
    }
}
