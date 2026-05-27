package com.example.backup.cli;

import com.example.backup.model.BackupRequest;
import com.example.backup.model.BackupResult;
import com.example.backup.model.DbType;
import com.example.backup.model.StorageDestination;
import com.example.backup.storage.StorageService;
import com.example.backup.status.BackupStatusService;
import com.example.backup.metrics.MetricsService;
import com.example.backup.strategy.BackupStrategy;
import com.example.backup.strategy.BackupStrategyFactory;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

@ShellComponent
public class BackupCommand {
    private final BackupStrategyFactory factory;
    private final StorageService storageService;
    private final BackupStatusService statusService;
    private final MetricsService metricsService;

    public BackupCommand(BackupStrategyFactory factory, StorageService storageService, BackupStatusService statusService, MetricsService metricsService) {
        this.factory = factory;
        this.storageService = storageService;
        this.statusService = statusService;
        this.metricsService = metricsService;
    }

    @ShellMethod(key = "start-backup", value = "Start a database backup")
    public String startBackup(
            @ShellOption(help = "Database type: POSTGRES or MYSQL") String dbType,
            @ShellOption(help = "DB host") String host,
            @ShellOption(help = "DB port") int port,
            @ShellOption(help = "DB username") String username,
            @ShellOption(help = "DB password") String password,
            @ShellOption(help = "Database name") String databaseName,
            @ShellOption(defaultValue = "false", help = "Compress backup") boolean compress,
            @ShellOption(defaultValue = "LOCAL", help = "Storage destination: LOCAL or S3") String storageDestination
    ) {
        DbType type = DbType.valueOf(dbType.toUpperCase());
        StorageDestination dest = StorageDestination.valueOf(storageDestination.toUpperCase());

        BackupRequest request = BackupRequest.builder()
                .dbType(type)
                .host(host)
                .port(port)
                .username(username)
                .password(password)
                .databaseName(databaseName)
                .compress(compress)
                .storageDestination(dest)
                .build();

        BackupStrategy strategy = factory.getStrategy(type);
        BackupResult result = strategy.execute(request);

        if (result.filePath() != null && !result.filePath().isEmpty()) {
            storageService.upload(result.filePath());
        }

        // record status and metrics
        statusService.record(result.status(), result.filePath());
        metricsService.recordBackup(type.name(), result.status(), result.executionTimeMs());

        return String.format("Backup finished: status=%s, time=%dms, path=%s",
                result.status(), result.executionTimeMs(), result.filePath());
    }
}
