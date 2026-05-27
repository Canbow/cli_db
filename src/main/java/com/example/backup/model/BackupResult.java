package com.example.backup.model;

public record BackupResult(String status, long executionTimeMs, String filePath) {
}
