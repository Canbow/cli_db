package com.example.backup.strategy;

import com.example.backup.model.DbType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class BackupStrategyFactoryTest {

    @Test
    public void selectsCorrectStrategy() {
        PostgresBackupStrategy p = new PostgresBackupStrategy();
        MySqlBackupStrategy m = new MySqlBackupStrategy();
        BackupStrategyFactory factory = new BackupStrategyFactory(List.of(p, m));

        BackupStrategy s1 = factory.getStrategy(DbType.POSTGRES);
        BackupStrategy s2 = factory.getStrategy(DbType.MYSQL);

        assertTrue(s1 instanceof PostgresBackupStrategy);
        assertTrue(s2 instanceof MySqlBackupStrategy);
    }
}
