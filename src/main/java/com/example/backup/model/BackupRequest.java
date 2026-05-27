package com.example.backup.model;

import java.util.Objects;

public class BackupRequest {
    private final DbType dbType;
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String databaseName;
    private final boolean compress;
    private final StorageDestination storageDestination;

    private BackupRequest(Builder builder) {
        this.dbType = builder.dbType;
        this.host = builder.host;
        this.port = builder.port;
        this.username = builder.username;
        this.password = builder.password;
        this.databaseName = builder.databaseName;
        this.compress = builder.compress;
        this.storageDestination = builder.storageDestination;
    }

    public DbType getDbType() {
        return dbType;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public boolean isCompress() {
        return compress;
    }

    public StorageDestination getStorageDestination() {
        return storageDestination;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private DbType dbType;
        private String host;
        private int port = -1;
        private String username;
        private String password;
        private String databaseName;
        private boolean compress;
        private StorageDestination storageDestination;

        private Builder() {
        }

        public Builder dbType(DbType dbType) {
            this.dbType = dbType;
            return this;
        }

        public Builder host(String host) {
            this.host = host;
            return this;
        }

        public Builder port(int port) {
            this.port = port;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder databaseName(String databaseName) {
            this.databaseName = databaseName;
            return this;
        }

        public Builder compress(boolean compress) {
            this.compress = compress;
            return this;
        }

        public Builder storageDestination(StorageDestination storageDestination) {
            this.storageDestination = storageDestination;
            return this;
        }

        public BackupRequest build() {
            Objects.requireNonNull(dbType, "dbType is required");
            Objects.requireNonNull(host, "host is required");
            if (port <= 0) throw new IllegalStateException("port must be set and > 0");
            Objects.requireNonNull(username, "username is required");
            Objects.requireNonNull(databaseName, "databaseName is required");
            Objects.requireNonNull(storageDestination, "storageDestination is required");
            return new BackupRequest(this);
        }
    }
}
