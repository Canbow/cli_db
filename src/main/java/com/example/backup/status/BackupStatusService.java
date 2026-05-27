package com.example.backup.status;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class BackupStatusService {
    private final AtomicReference<Status> last = new AtomicReference<>();

    public void record(String status, String path) {
        last.set(new Status(status, path, Instant.now()));
    }

    public Status lastStatus() {
        return last.get();
    }

    public static final class Status {
        private final String status;
        private final String filePath;
        private final Instant timestamp;

        public Status(String status, String filePath, Instant timestamp) {
            this.status = status;
            this.filePath = filePath;
            this.timestamp = timestamp;
        }

        public String getStatus() {
            return status;
        }

        public String getFilePath() {
            return filePath;
        }

        public Instant getTimestamp() {
            return timestamp;
        }
    }
}
