package gg.drak.scaffold.config;

import gg.drak.scaffold.Scaffold;
import gg.drak.thebase.storage.resources.flat.simple.SimpleConfiguration;
import host.plas.bou.sql.ConnectorSet;
import host.plas.bou.sql.DatabaseType;

/**
 * Database connection settings from {@code database-info.yml}.
 */
public final class DatabaseConfig extends SimpleConfiguration {
    public DatabaseConfig() {
        super("database-info.yml", Scaffold.getInstance(), true);
    }

    @Override
    public void init() {
        getKind();
        getHost();
        getPort();
        getUsername();
        getPassword();
        getDatabase();
        getTablePrefix();
        getSqliteFileName();
        getH2FileName();
        getMongoUri();
        getMongoDatabase();
    }

    /**
     * @return configured backend: MYSQL, SQLITE, H2, or MONGODB
     */
    public String getKind() {
        reloadResource();
        return getOrSetDefault("database.type", "SQLITE").toUpperCase().trim();
    }

    public String getHost() {
        reloadResource();
        return getOrSetDefault("database.host", "localhost");
    }

    public int getPort() {
        reloadResource();
        return getOrSetDefault("database.port", 3306);
    }

    public String getUsername() {
        reloadResource();
        return getOrSetDefault("database.username", "root");
    }

    public String getPassword() {
        reloadResource();
        return getOrSetDefault("database.password", "password");
    }

    public String getDatabase() {
        reloadResource();
        return getOrSetDefault("database.database", "scaffold");
    }

    public String getTablePrefix() {
        reloadResource();
        return getOrSetDefault("database.table-prefix", "scaffold_");
    }

    public String getSqliteFileName() {
        reloadResource();
        return getOrSetDefault("database.sqlite-file-name", "scaffold.db");
    }

    public String getH2FileName() {
        reloadResource();
        return getOrSetDefault("database.h2-file-name", "scaffold-h2");
    }

    public String getMongoUri() {
        reloadResource();
        return getOrSetDefault("database.mongo-uri", "mongodb://localhost:27017");
    }

    public String getMongoDatabase() {
        reloadResource();
        return getOrSetDefault("database.mongo-database", "scaffold");
    }

    /**
     * Maps MYSQL/SQLITE onto BOU {@link DatabaseType}. H2 and Mongo are handled separately.
     */
    public DatabaseType getBouType() {
        String kind = getKind();
        if (kind.equals("MYSQL") || kind.equals("MARIADB")) {
            return DatabaseType.MYSQL;
        }
        return DatabaseType.SQLITE;
    }

    public ConnectorSet getConnectorSet() {
        return new ConnectorSet(
                getBouType(),
                getHost(),
                getPort(),
                getDatabase(),
                getUsername(),
                getPassword(),
                getTablePrefix(),
                getSqliteFileName()
        );
    }
}
