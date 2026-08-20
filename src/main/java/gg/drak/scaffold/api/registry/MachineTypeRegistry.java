package gg.drak.scaffold.api.registry;

import gg.drak.scaffold.machine.MachineDefinition;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.Optional;

/**
 * Ticking machine definitions keyed by item id.
 */
public interface MachineTypeRegistry {
    /**
     * @param definition machine behaviour and energy settings
     */
    void register(MachineDefinition definition);

    /**
     * @param key item key
     * @return definition if present
     */
    Optional<MachineDefinition> get(NamespacedKey key);

    /**
     * @return all machines
     */
    Collection<MachineDefinition> all();
}
