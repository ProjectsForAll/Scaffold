package gg.drak.scaffold.storage;

import gg.drak.scaffold.Scaffold;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loaded-chunk cache in front of {@link StorageBackend}.
 */
public final class BlockStore {
    private final StorageBackend backend;
    private final Map<String, BlockRecord> loaded = new ConcurrentHashMap<>();
    private final Map<UUID, UserRecord> users = new ConcurrentHashMap<>();

    public BlockStore(StorageBackend backend) {
        this.backend = backend;
    }

    public StorageBackend backend() {
        return this.backend;
    }

    public void loadChunk(Chunk chunk) {
        List<BlockRecord> records = this.backend.loadChunk(chunk.getWorld().getName(), chunk.getX(), chunk.getZ());
        for (BlockRecord record : records) {
            this.loaded.put(record.locationKey(), record);
        }
    }

    public void unloadChunk(Chunk chunk) {
        String prefix = chunk.getWorld().getName() + ":";
        this.loaded.values().removeIf(record -> {
            if (record.world().equals(chunk.getWorld().getName()) && record.chunkX() == chunk.getX() && record.chunkZ() == chunk.getZ()) {
                this.backend.saveBlock(record);
                return true;
            }
            return record.locationKey().startsWith(prefix) && false;
        });
    }

    public Optional<BlockRecord> get(Location location) {
        if (location.getWorld() == null) {
            return Optional.empty();
        }
        String key = key(location);
        BlockRecord cached = this.loaded.get(key);
        if (cached != null) {
            return Optional.of(cached);
        }
        Optional<BlockRecord> loaded = this.backend.loadBlock(
                location.getWorld().getName(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
        loaded.ifPresent(record -> this.loaded.put(key, record));
        return loaded;
    }

    public BlockRecord put(Location location, String itemId) {
        BlockRecord record = new BlockRecord(
                location.getWorld().getName(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ(),
                itemId
        );
        this.loaded.put(record.locationKey(), record);
        this.backend.saveBlock(record);
        return record;
    }

    public void save(BlockRecord record) {
        this.loaded.put(record.locationKey(), record);
        this.backend.saveBlock(record);
    }

    public void remove(Location location) {
        this.loaded.remove(key(location));
        this.backend.deleteBlock(
                location.getWorld().getName(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }

    public UserRecord user(UUID uuid) {
        return this.users.computeIfAbsent(uuid, id -> this.backend.loadUser(id).orElseGet(() -> new UserRecord(id)));
    }

    public void saveUser(UserRecord user) {
        this.users.put(user.uuid(), user);
        this.backend.saveUser(user);
    }

    public void flush() {
        for (BlockRecord record : this.loaded.values()) {
            this.backend.saveBlock(record);
        }
        for (UserRecord user : this.users.values()) {
            this.backend.saveUser(user);
        }
    }

    public void loadWorld(World world) {
        for (Chunk chunk : world.getLoadedChunks()) {
            this.loadChunk(chunk);
        }
    }

    public void loadOnlineWorlds() {
        Bukkit.getWorlds().forEach(this::loadWorld);
    }

    public Iterable<BlockRecord> loadedBlocks() {
        return this.loaded.values();
    }

    private static String key(Location location) {
        return location.getWorld().getName() + ":" + location.getBlockX() + ":" + location.getBlockY() + ":" + location.getBlockZ();
    }
}
