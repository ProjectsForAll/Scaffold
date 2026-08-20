package gg.drak.scaffold.storage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence for players and placed custom blocks. Implementations exist for SQL and Mongo.
 */
public interface StorageBackend {
    /**
     * Opens connections and creates collections/tables.
     */
    void open();

    /**
     * Flushes and closes connections.
     */
    void close();

    Optional<UserRecord> loadUser(UUID uuid);

    void saveUser(UserRecord user);

    Optional<BlockRecord> loadBlock(String world, int x, int y, int z);

    void saveBlock(BlockRecord block);

    void deleteBlock(String world, int x, int y, int z);

    List<BlockRecord> loadChunk(String world, int chunkX, int chunkZ);
}
