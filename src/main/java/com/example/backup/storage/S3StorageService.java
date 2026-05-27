package com.example.backup.storage;

import com.example.backup.config.BackupProperties;
import com.example.backup.status.BackupStatusService;
import com.example.backup.util.RetryUtil;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class S3StorageService implements StorageService {
    private static final Logger log = LoggerFactory.getLogger(S3StorageService.class);

    private final BackupProperties properties;
    private final BackupStatusService statusService;
    private final S3Client s3Client;

    public S3StorageService(BackupProperties properties, BackupStatusService statusService, S3Client s3Client) {
        this.properties = properties;
        this.statusService = statusService;
        this.s3Client = s3Client;
    }

    @Override
    @Async("backupTaskExecutor")
    public void upload(String filePath) {
        // Stub - real S3 upload logic should be implemented later
        int attempts = properties.getStorage().getUploadRetries();
        try {
            RetryUtil.retry(() -> {
                log.info("(async) Uploading file to S3 bucket {}: {}", properties.getStorage().getS3Bucket(), filePath);
                PutObjectRequest req = PutObjectRequest.builder()
                        .bucket(properties.getStorage().getS3Bucket())
                        .key(Path.of(filePath).getFileName().toString())
                        .build();
                PutObjectResponse resp = s3Client.putObject(req, RequestBody.fromFile(Path.of(filePath)));
                log.debug("S3 putObject response: {}", resp);
                statusService.record("UPLOADED", filePath);
                return null;
            }, attempts, 1000L);
        } catch (Exception e) {
            log.error("Failed to upload to S3 after {} attempts: {}", attempts, e.toString());
            statusService.record("UPLOAD_FAILED", filePath);
        }
    }
}
