package gg.drak.scaffold.api.registry;

import org.bukkit.NamespacedKey;

import java.util.Set;
import java.util.UUID;

/**
 * Per-player research unlocks.
 */
public interface ResearchAPI {
    /**
     * @param player player id
     * @param research research key
     * @return whether the player has unlocked it
     */
    boolean has(UUID player, NamespacedKey research);

    /**
     * @param player player id
     * @param research research key
     */
    void unlock(UUID player, NamespacedKey research);

    /**
     * @param player player id
     * @return unlocked research keys
     */
    Set<NamespacedKey> unlocked(UUID player);
}
