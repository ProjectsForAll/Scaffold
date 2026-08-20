package gg.drak.scaffold.storage;

import gg.drak.scaffold.Scaffold;

/**
 * Picks a {@link StorageBackend} from {@code database-info.yml}.
 */
public final class StorageFactory {
    private StorageFactory() {
    }

    public static StorageBackend create() {
        String kind = Scaffold.getDatabaseConfig().getKind();
        return switch (kind) {
            case "H2" -> new H2StorageBackend();
            case "MONGODB", "MONGO" -> new MongoStorageBackend();
            default -> new SqlStorageBackend();
        };
    }
}
