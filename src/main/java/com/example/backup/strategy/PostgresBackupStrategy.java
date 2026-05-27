package com.example.backup.strategy;

import com.example.backup.model.BackupRequest;
import com.example.backup.model.BackupResult;
import org.springframework.stereotype.Component;

@Component
public class PostgresBackupStrategy implements BackupStrategy {

    @Override
    public BackupResult execute(BackupRequest request) {
        // Stub implementation - real dump logic (ProcessBuilder) not implemented yet
        return new BackupResult("SUCCESS", 0L, "/tmp/postgres-dump.sql");
    }
}
