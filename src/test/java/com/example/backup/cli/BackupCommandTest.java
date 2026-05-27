package com.example.backup.cli;

import com.example.backup.model.BackupResult;
import com.example.backup.model.DbType;
import com.example.backup.status.BackupStatusService;
import com.example.backup.storage.StorageService;
import com.example.backup.strategy.BackupStrategy;
import com.example.backup.strategy.BackupStrategyFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BackupCommandTest {

    @Test
    public void startBackupInvokesStrategyAndStorage() {
        BackupStrategyFactory factory = Mockito.mock(BackupStrategyFactory.class);
        StorageService storage = Mockito.mock(StorageService.class);
        BackupStatusService status = Mockito.mock(BackupStatusService.class);

        BackupStrategy strategy = Mockito.mock(BackupStrategy.class);
        when(factory.getStrategy(any())).thenReturn(strategy);
        when(strategy.execute(any())).thenReturn(new BackupResult("SUCCESS", 10L, "/tmp/dump.sql"));

        com.example.backup.metrics.MetricsService metrics = Mockito.mock(com.example.backup.metrics.MetricsService.class);
        BackupCommand cmd = new BackupCommand(factory, storage, status, metrics);

        String out = cmd.startBackup("POSTGRES", "localhost", 5432, "u", "p", "db", false, "LOCAL");

        assertTrue(out.contains("status=SUCCESS"));
        verify(storage, times(1)).upload("/tmp/dump.sql");
        verify(status, times(1)).record("SUCCESS", "/tmp/dump.sql");
    }
}
