package gg.drak.scaffold.research;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldKeys;
import gg.drak.scaffold.api.registry.ResearchAPI;
import gg.drak.scaffold.storage.BlockStore;
import gg.drak.scaffold.storage.UserRecord;
import org.bukkit.NamespacedKey;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Research stored on {@link UserRecord}.
 */
public final class ResearchService implements ResearchAPI {
    private final BlockStore store;

    public ResearchService(BlockStore store) {
        this.store = store;
    }

    @Override
    public boolean has(UUID player, NamespacedKey research) {
        if (research == null) {
            return true;
        }
        return this.store.user(player).research().contains(research.toString());
    }

    @Override
    public void unlock(UUID player, NamespacedKey research) {
        UserRecord user = this.store.user(player);
        user.research().add(research.toString());
        this.store.saveUser(user);
    }

    @Override
    public Set<NamespacedKey> unlocked(UUID player) {
        Set<NamespacedKey> keys = new HashSet<>();
        for (String raw : this.store.user(player).research()) {
            keys.add(ScaffoldKeys.of(raw.contains(":") ? raw : raw));
        }
        return keys;
    }
}
