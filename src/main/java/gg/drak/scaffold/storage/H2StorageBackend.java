package gg.drak.scaffold.storage;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.config.DatabaseConfig;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * File-backed H2 using the driver from {@code plugin.yml} libraries.
 */
public final class H2StorageBackend implements StorageBackend {
    private Connection connection;
    private final String prefix;

    public H2StorageBackend() {
        this.prefix = Scaffold.getDatabaseConfig().getTablePrefix();
    }

    @Override
    public void open() {
        try {
            Class.forName("org.h2.Driver");
            DatabaseConfig config = Scaffold.getDatabaseConfig();
            File file = new File(Scaffold.getInstance().getDataFolder(), config.getH2FileName());
            File parent = file.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            String path = file.getAbsolutePath().replace('\\', '/');
            this.connection = DriverManager.getConnection("jdbc:h2:file:" + path + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE");
            try (Statement statement = this.connection.createStatement()) {
                for (String part : SqlStatements.createH2Tables(this.prefix).split(";;")) {
                    String sql = part.trim();
                    if (sql.isEmpty()) {
                        continue;
                    }
                    statement.execute(sql);
                }
            }
        } catch (Exception exception) {
            SqlStatements.warn(exception);
        }
    }

    @Override
    public void close() {
        try {
            if (this.connection != null) {
                this.connection.close();
            }
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
    }

    @Override
    public Optional<UserRecord> loadUser(UUID uuid) {
        try (PreparedStatement stmt = this.connection.prepareStatement(
                "SELECT uuid, research, stats FROM `" + this.prefix + "users` WHERE uuid = ?")) {
            stmt.setString(1, uuid.toString());
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(new UserRecord(
                            uuid,
                            UserRecord.parseResearch(resultSet.getString("research")),
                            resultSet.getString("stats")
                    ));
                }
            }
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
        return Optional.empty();
    }

    @Override
    public void saveUser(UserRecord user) {
        String sql = "MERGE INTO `" + this.prefix + "users` (uuid, research, stats) KEY (uuid) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql)) {
            stmt.setString(1, user.uuid().toString());
            stmt.setString(2, user.researchCsv());
            stmt.setString(3, user.statsJson());
            stmt.executeUpdate();
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
    }

    @Override
    public Optional<BlockRecord> loadBlock(String world, int x, int y, int z) {
        String sql = "SELECT world, x, y, z, item_id, energy, fluid_id, fluid_amount, cargo_channel, extra FROM `"
                + this.prefix + "blocks` WHERE world = ? AND x = ? AND y = ? AND z = ?";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql)) {
            stmt.setString(1, world);
            stmt.setInt(2, x);
            stmt.setInt(3, y);
            stmt.setInt(4, z);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(read(resultSet));
                }
            }
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
        return Optional.empty();
    }

    @Override
    public void saveBlock(BlockRecord block) {
        String sql = "MERGE INTO `" + this.prefix + "blocks` (world, x, y, z, chunk_x, chunk_z, item_id, energy, fluid_id, fluid_amount, cargo_channel, extra) "
                + "KEY (world, x, y, z) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = this.connection.prepareStatement(sql)) {
            stmt.setString(1, block.world());
            stmt.setInt(2, block.x());
            stmt.setInt(3, block.y());
            stmt.setInt(4, block.z());
            stmt.setInt(5, block.chunkX());
            stmt.setInt(6, block.chunkZ());
            stmt.setString(7, block.itemId());
            stmt.setInt(8, block.energy());
            stmt.setString(9, block.fluidId());
            stmt.setInt(10, block.fluidAmount());
            stmt.setInt(11, block.cargoChannel());
            stmt.setString(12, block.extraJson());
            stmt.executeUpdate();
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
    }

    @Override
    public void deleteBlock(String world, int x, int y, int z) {
        try (PreparedStatement stmt = this.connection.prepareStatement(
                "DELETE FROM `" + this.prefix + "blocks` WHERE world = ? AND x = ? AND y = ? AND z = ?")) {
            stmt.setString(1, world);
            stmt.setInt(2, x);
            stmt.setInt(3, y);
            stmt.setInt(4, z);
            stmt.executeUpdate();
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
    }

    @Override
    public List<BlockRecord> loadChunk(String world, int chunkX, int chunkZ) {
        List<BlockRecord> list = new ArrayList<>();
        try (PreparedStatement stmt = this.connection.prepareStatement(
                "SELECT world, x, y, z, item_id, energy, fluid_id, fluid_amount, cargo_channel, extra FROM `"
                        + this.prefix + "blocks` WHERE world = ? AND chunk_x = ? AND chunk_z = ?")) {
            stmt.setString(1, world);
            stmt.setInt(2, chunkX);
            stmt.setInt(3, chunkZ);
            try (ResultSet resultSet = stmt.executeQuery()) {
                while (resultSet.next()) {
                    list.add(read(resultSet));
                }
            }
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
        return list;
    }

    private static BlockRecord read(ResultSet resultSet) throws SQLException {
        BlockRecord record = new BlockRecord(
                resultSet.getString("world"),
                resultSet.getInt("x"),
                resultSet.getInt("y"),
                resultSet.getInt("z"),
                resultSet.getString("item_id")
        );
        record.setEnergy(resultSet.getInt("energy"));
        record.setFluidId(resultSet.getString("fluid_id"));
        record.setFluidAmount(resultSet.getInt("fluid_amount"));
        record.setCargoChannel(resultSet.getInt("cargo_channel"));
        record.setExtraJson(resultSet.getString("extra"));
        return record;
    }
}
