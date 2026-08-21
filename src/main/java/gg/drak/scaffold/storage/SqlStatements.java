package gg.drak.scaffold.storage;

import gg.drak.scaffold.Scaffold;
import host.plas.bou.sql.ConnectorSet;
import host.plas.bou.sql.DatabaseType;

import java.sql.SQLException;

/**
 * SQL dialect snippets. H2 uses SQLite-like types with MySQL-like upsert where needed.
 */
public final class SqlStatements {
    private SqlStatements() {
    }

    public static String createDatabase(ConnectorSet set) {
        if (set.getType() == DatabaseType.MYSQL) {
            return "CREATE DATABASE IF NOT EXISTS `" + set.getDatabase() + "`;";
        }
        return "";
    }

    public static String createTables(ConnectorSet set, boolean h2) {
        String prefix = set.getTablePrefix();
        if (h2) {
            return createH2Tables(prefix);
        }
        if (set.getType() == DatabaseType.MYSQL) {
            return "CREATE TABLE IF NOT EXISTS `" + prefix + "users` (" +
                    "uuid VARCHAR(36) NOT NULL, " +
                    "research TEXT, " +
                    "stats TEXT, " +
                    "PRIMARY KEY (uuid)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;;" +
                    "CREATE TABLE IF NOT EXISTS `" + prefix + "blocks` (" +
                    "world VARCHAR(64) NOT NULL, " +
                    "x INT NOT NULL, " +
                    "y INT NOT NULL, " +
                    "z INT NOT NULL, " +
                    "chunk_x INT NOT NULL, " +
                    "chunk_z INT NOT NULL, " +
                    "item_id VARCHAR(128) NOT NULL, " +
                    "energy INT NOT NULL DEFAULT 0, " +
                    "fluid_id VARCHAR(64), " +
                    "fluid_amount INT NOT NULL DEFAULT 0, " +
                    "cargo_channel INT NOT NULL DEFAULT 0, " +
                    "extra TEXT, " +
                    "PRIMARY KEY (world, x, y, z)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;;";
        }
        return "CREATE TABLE IF NOT EXISTS `" + prefix + "users` (" +
                "uuid TEXT NOT NULL, " +
                "research TEXT, " +
                "stats TEXT, " +
                "PRIMARY KEY (uuid)" +
                ");;" +
                "CREATE TABLE IF NOT EXISTS `" + prefix + "blocks` (" +
                "world TEXT NOT NULL, " +
                "x INT NOT NULL, " +
                "y INT NOT NULL, " +
                "z INT NOT NULL, " +
                "chunk_x INT NOT NULL, " +
                "chunk_z INT NOT NULL, " +
                "item_id TEXT NOT NULL, " +
                "energy INT NOT NULL DEFAULT 0, " +
                "fluid_id TEXT, " +
                "fluid_amount INT NOT NULL DEFAULT 0, " +
                "cargo_channel INT NOT NULL DEFAULT 0, " +
                "extra TEXT, " +
                "PRIMARY KEY (world, x, y, z)" +
                ");;";
    }

    /**
     * H2 is opened with {@code MODE=MySQL}. That mode rejects {@code TEXT} primary keys
     * (MySQL does too), so columns must be {@code VARCHAR} and there must be no {@code ENGINE} clause.
     */
    public static String createH2Tables(String prefix) {
        return "CREATE TABLE IF NOT EXISTS `" + prefix + "users` (" +
                "uuid VARCHAR(36) NOT NULL, " +
                "research LONGTEXT, " +
                "stats LONGTEXT, " +
                "PRIMARY KEY (uuid)" +
                ");;" +
                "CREATE TABLE IF NOT EXISTS `" + prefix + "blocks` (" +
                "world VARCHAR(64) NOT NULL, " +
                "x INT NOT NULL, " +
                "y INT NOT NULL, " +
                "z INT NOT NULL, " +
                "chunk_x INT NOT NULL, " +
                "chunk_z INT NOT NULL, " +
                "item_id VARCHAR(128) NOT NULL, " +
                "energy INT NOT NULL DEFAULT 0, " +
                "fluid_id VARCHAR(64), " +
                "fluid_amount INT NOT NULL DEFAULT 0, " +
                "cargo_channel INT NOT NULL DEFAULT 0, " +
                "extra LONGTEXT, " +
                "PRIMARY KEY (world, x, y, z)" +
                ");;";
    }

    public static String selectUser(ConnectorSet set) {
        return "SELECT uuid, research, stats FROM `" + set.getTablePrefix() + "users` WHERE uuid = ?;";
    }

    public static String upsertUser(ConnectorSet set, boolean mysql) {
        String table = "`" + set.getTablePrefix() + "users`";
        if (mysql) {
            return "INSERT INTO " + table + " (uuid, research, stats) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE research = VALUES(research), stats = VALUES(stats);";
        }
        return "INSERT INTO " + table + " (uuid, research, stats) VALUES (?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET research = excluded.research, stats = excluded.stats;";
    }

    public static String selectBlock(ConnectorSet set) {
        return "SELECT world, x, y, z, item_id, energy, fluid_id, fluid_amount, cargo_channel, extra FROM `"
                + set.getTablePrefix() + "blocks` WHERE world = ? AND x = ? AND y = ? AND z = ?;";
    }

    public static String selectChunk(ConnectorSet set) {
        return "SELECT world, x, y, z, item_id, energy, fluid_id, fluid_amount, cargo_channel, extra FROM `"
                + set.getTablePrefix() + "blocks` WHERE world = ? AND chunk_x = ? AND chunk_z = ?;";
    }

    public static String upsertBlock(ConnectorSet set, boolean mysql) {
        String table = "`" + set.getTablePrefix() + "blocks`";
        String cols = " (world, x, y, z, chunk_x, chunk_z, item_id, energy, fluid_id, fluid_amount, cargo_channel, extra) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        if (mysql) {
            return "INSERT INTO " + table + cols + " ON DUPLICATE KEY UPDATE item_id = VALUES(item_id), energy = VALUES(energy), fluid_id = VALUES(fluid_id), fluid_amount = VALUES(fluid_amount), cargo_channel = VALUES(cargo_channel), extra = VALUES(extra);";
        }
        return "INSERT INTO " + table + cols + " ON CONFLICT(world, x, y, z) DO UPDATE SET item_id = excluded.item_id, energy = excluded.energy, fluid_id = excluded.fluid_id, fluid_amount = excluded.fluid_amount, cargo_channel = excluded.cargo_channel, extra = excluded.extra;";
    }

    public static String deleteBlock(ConnectorSet set) {
        return "DELETE FROM `" + set.getTablePrefix() + "blocks` WHERE world = ? AND x = ? AND y = ? AND z = ?;";
    }

    public static void warn(Exception exception) {
        String extra = "";
        if (exception instanceof SQLException sql) {
            extra = " (SQLState " + sql.getSQLState() + ")";
        }
        Scaffold.getInstance().logWarning("Storage error: " + exception.getMessage() + extra);
    }
}
