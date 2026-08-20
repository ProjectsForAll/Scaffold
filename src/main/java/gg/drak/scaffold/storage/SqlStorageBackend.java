package gg.drak.scaffold.storage;

import gg.drak.scaffold.Scaffold;
import host.plas.bou.sql.DBOperator;
import host.plas.bou.sql.DatabaseType;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

/**
 * MySQL and SQLite backend using BOU {@link DBOperator}.
 */
public final class SqlStorageBackend extends DBOperator implements StorageBackend {
    private final boolean mysql;

    public SqlStorageBackend() {
        super(Scaffold.getDatabaseConfig().getConnectorSet(), Scaffold.getInstance());
        this.mysql = getConnectorSet().getType() == DatabaseType.MYSQL;
    }

    @Override
    public void ensureDatabase() {
        String sql = SqlStatements.createDatabase(getConnectorSet());
        if (!sql.isBlank()) {
            execute(sql, stmt -> {
            });
        }
    }

    @Override
    public void ensureTables() {
        execute(SqlStatements.createTables(getConnectorSet(), false), stmt -> {
        });
    }

    @Override
    public void open() {
        ensureUsable();
    }

    @Override
    public void close() {
        shutdown();
    }

    @Override
    public Optional<UserRecord> loadUser(UUID uuid) {
        ensureUsable();
        AtomicReference<UserRecord> found = new AtomicReference<>();
        executeQuery(SqlStatements.selectUser(getConnectorSet()), stmt -> {
            try {
                stmt.setString(1, uuid.toString());
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        }, resultSet -> {
            try {
                if (resultSet.next()) {
                    found.set(new UserRecord(
                            uuid,
                            UserRecord.parseResearch(resultSet.getString("research")),
                            resultSet.getString("stats")
                    ));
                }
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        });
        return Optional.ofNullable(found.get());
    }

    @Override
    public void saveUser(UserRecord user) {
        ensureUsable();
        execute(SqlStatements.upsertUser(getConnectorSet(), this.mysql), stmt -> {
            try {
                stmt.setString(1, user.uuid().toString());
                stmt.setString(2, user.researchCsv());
                stmt.setString(3, user.statsJson());
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        });
    }

    @Override
    public Optional<BlockRecord> loadBlock(String world, int x, int y, int z) {
        ensureUsable();
        AtomicReference<BlockRecord> found = new AtomicReference<>();
        executeQuery(SqlStatements.selectBlock(getConnectorSet()), stmt -> {
            try {
                stmt.setString(1, world);
                stmt.setInt(2, x);
                stmt.setInt(3, y);
                stmt.setInt(4, z);
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        }, resultSet -> {
            try {
                if (resultSet.next()) {
                    found.set(readBlock(resultSet));
                }
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        });
        return Optional.ofNullable(found.get());
    }

    @Override
    public void saveBlock(BlockRecord block) {
        ensureUsable();
        execute(SqlStatements.upsertBlock(getConnectorSet(), this.mysql), stmt -> bindBlock(stmt, block));
    }

    @Override
    public void deleteBlock(String world, int x, int y, int z) {
        ensureUsable();
        execute(SqlStatements.deleteBlock(getConnectorSet()), stmt -> {
            try {
                stmt.setString(1, world);
                stmt.setInt(2, x);
                stmt.setInt(3, y);
                stmt.setInt(4, z);
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        });
    }

    @Override
    public List<BlockRecord> loadChunk(String world, int chunkX, int chunkZ) {
        ensureUsable();
        List<BlockRecord> list = new ArrayList<>();
        executeQuery(SqlStatements.selectChunk(getConnectorSet()), stmt -> {
            try {
                stmt.setString(1, world);
                stmt.setInt(2, chunkX);
                stmt.setInt(3, chunkZ);
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        }, resultSet -> {
            try {
                while (resultSet.next()) {
                    list.add(readBlock(resultSet));
                }
            } catch (SQLException exception) {
                SqlStatements.warn(exception);
            }
        });
        return list;
    }

    private static BlockRecord readBlock(java.sql.ResultSet resultSet) throws SQLException {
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

    private static void bindBlock(java.sql.PreparedStatement stmt, BlockRecord block) {
        try {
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
        } catch (SQLException exception) {
            SqlStatements.warn(exception);
        }
    }
}
