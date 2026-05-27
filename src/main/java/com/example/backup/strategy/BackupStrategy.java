package com.example.backup.strategy;

import com.example.backup.model.BackupRequest;
import com.example.backup.model.BackupResult;

public interface BackupStrategy {
    BackupResult execute(BackupRequest request);
}
