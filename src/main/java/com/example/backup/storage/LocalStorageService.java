package com.example.backup.storage;

import com.example.backup.config.BackupProperties;
import com.example.backup.status.BackupStatusService;
import com.example.backup.util.RetryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class LocalStorageService implements StorageService {
    private static final Logger log = LoggerFactory.getLogger(LocalStorageService.class);

    private final BackupProperties properties;
    private final BackupStatusService statusService;

    public LocalStorageService(BackupProperties properties, BackupStatusService statusService) {
        this.properties = properties;
        this.statusService = statusService;
    }

    @Override
    @Async("backupTaskExecutor")
    public void upload(String filePath) {
        int attempts = properties.getStorage().getUploadRetries();
        try {
            RetryUtil.retry(() -> {
                Path source = Path.of(filePath);
                File destDir = new File(properties.getStorage().getLocalPath());
                if (!destDir.exists()) destDir.mkdirs();
                Path dest = destDir.toPath().resolve(source.getFileName());
                log.info("(async) Moving backup file to local storage: {} -> {}", source, dest);
                try {
                    Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                statusService.record("STORED_LOCAL", dest.toString());
                return null;
            }, attempts, 200L);
        } catch (Exception e) {
            log.error("Failed to store backup locally after {} attempts: {}", attempts, e.toString());
            statusService.record("STORE_FAILED", filePath);
        }
    }
}
