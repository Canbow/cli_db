package com.example.backup.storage;

import com.example.backup.config.BackupProperties;
import com.example.backup.status.BackupStatusService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class S3StorageServiceTest {

    @Test
    public void uploadsToS3Client() throws Exception {
        Path srcFile = Files.createTempFile("dump", ".sql");
        Files.writeString(srcFile, "data");

        BackupProperties props = new BackupProperties();
        props.getStorage().setS3Bucket("test-bucket");
        props.getStorage().setUploadRetries(1);

        BackupStatusService status = new BackupStatusService();

        S3Client s3 = Mockito.mock(S3Client.class);
        when(s3.putObject(any(software.amazon.awssdk.services.s3.model.PutObjectRequest.class), any(RequestBody.class)))
            .thenReturn(PutObjectResponse.builder().build());

        S3StorageService svc = new S3StorageService(props, status, s3);
        svc.upload(srcFile.toString());

        verify(s3, times(1)).putObject(any(software.amazon.awssdk.services.s3.model.PutObjectRequest.class), any(RequestBody.class));
    }
}
