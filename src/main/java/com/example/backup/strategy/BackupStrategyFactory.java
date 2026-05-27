package com.example.backup.strategy;

import com.example.backup.model.DbType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BackupStrategyFactory {
    private final List<BackupStrategy> strategies;

    public BackupStrategyFactory(List<BackupStrategy> strategies) {
        this.strategies = strategies;
    }

    public BackupStrategy getStrategy(DbType type) {
        for (BackupStrategy s : strategies) {
            if (type == DbType.POSTGRES && s instanceof PostgresBackupStrategy) {
                return s;
            }
            if (type == DbType.MYSQL && s instanceof MySqlBackupStrategy) {
                return s;
            }
        }
        throw new IllegalArgumentException("No backup strategy found for type: " + type);
    }
}
