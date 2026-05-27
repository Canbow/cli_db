package com.example.backup.storage;

import com.example.backup.config.BackupProperties;
import com.example.backup.status.BackupStatusService;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocalStorageServiceTest {

    @Test
    public void copiesFileToLocalPath() throws IOException {
        Path tempDir = Files.createTempDirectory("backup-test");
        Path srcFile = Files.createTempFile("dump", ".sql");
        Files.writeString(srcFile, "hello");

        BackupProperties props = new BackupProperties();
        props.getStorage().setLocalPath(tempDir.toString());
        BackupStatusService status = new BackupStatusService();

        LocalStorageService svc = new LocalStorageService(props, status);
        svc.upload(srcFile.toString());

        Path dest = tempDir.resolve(srcFile.getFileName());
        assertTrue(Files.exists(dest));
    }
}
