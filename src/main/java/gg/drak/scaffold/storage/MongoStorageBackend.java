package gg.drak.scaffold.storage;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.config.DatabaseConfig;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * MongoDB backend using the driver from {@code plugin.yml} libraries.
 */
public final class MongoStorageBackend implements StorageBackend {
    private MongoClient client;
    private MongoCollection<Document> users;
    private MongoCollection<Document> blocks;

    @Override
    public void open() {
        DatabaseConfig config = Scaffold.getDatabaseConfig();
        this.client = MongoClients.create(config.getMongoUri());
        MongoDatabase database = this.client.getDatabase(config.getMongoDatabase());
        String prefix = config.getTablePrefix();
        this.users = database.getCollection(prefix + "users");
        this.blocks = database.getCollection(prefix + "blocks");
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.close();
        }
    }

    @Override
    public Optional<UserRecord> loadUser(UUID uuid) {
        Document document = this.users.find(Filters.eq("_id", uuid.toString())).first();
        if (document == null) {
            return Optional.empty();
        }
        return Optional.of(new UserRecord(
                uuid,
                UserRecord.parseResearch(document.getString("research")),
                document.getString("stats")
        ));
    }

    @Override
    public void saveUser(UserRecord user) {
        Document document = new Document("_id", user.uuid().toString())
                .append("research", user.researchCsv())
                .append("stats", user.statsJson());
        this.users.replaceOne(Filters.eq("_id", user.uuid().toString()), document, new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<BlockRecord> loadBlock(String world, int x, int y, int z) {
        Document document = this.blocks.find(Filters.eq("_id", key(world, x, y, z))).first();
        return Optional.ofNullable(fromDocument(document));
    }

    @Override
    public void saveBlock(BlockRecord block) {
        Document document = new Document("_id", block.locationKey())
                .append("world", block.world())
                .append("x", block.x())
                .append("y", block.y())
                .append("z", block.z())
                .append("chunk_x", block.chunkX())
                .append("chunk_z", block.chunkZ())
                .append("item_id", block.itemId())
                .append("energy", block.energy())
                .append("fluid_id", block.fluidId())
                .append("fluid_amount", block.fluidAmount())
                .append("cargo_channel", block.cargoChannel())
                .append("extra", block.extraJson());
        this.blocks.replaceOne(Filters.eq("_id", block.locationKey()), document, new ReplaceOptions().upsert(true));
    }

    @Override
    public void deleteBlock(String world, int x, int y, int z) {
        this.blocks.deleteOne(Filters.eq("_id", key(world, x, y, z)));
    }

    @Override
    public List<BlockRecord> loadChunk(String world, int chunkX, int chunkZ) {
        List<BlockRecord> list = new ArrayList<>();
        for (Document document : this.blocks.find(Filters.and(
                Filters.eq("world", world),
                Filters.eq("chunk_x", chunkX),
                Filters.eq("chunk_z", chunkZ)
        ))) {
            BlockRecord record = fromDocument(document);
            if (record != null) {
                list.add(record);
            }
        }
        return list;
    }

    private static String key(String world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    private static BlockRecord fromDocument(Document document) {
        if (document == null) {
            return null;
        }
        BlockRecord record = new BlockRecord(
                document.getString("world"),
                document.getInteger("x", 0),
                document.getInteger("y", 0),
                document.getInteger("z", 0),
                document.getString("item_id")
        );
        record.setEnergy(document.getInteger("energy", 0));
        record.setFluidId(document.getString("fluid_id"));
        record.setFluidAmount(document.getInteger("fluid_amount", 0));
        record.setCargoChannel(document.getInteger("cargo_channel", 0));
        record.setExtraJson(document.getString("extra"));
        return record;
    }
}
