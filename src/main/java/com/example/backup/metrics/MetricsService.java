package com.example.backup.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class MetricsService {
    private final MeterRegistry registry;

    public MetricsService(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordBackup(String dbType, String status, long durationMs) {
        Counter.builder("backup_runs_total")
                .tag("db", dbType)
                .tag("status", status)
                .description("Total backup runs by database and status")
                .register(registry)
                .increment();

        Timer.builder("backup_duration_ms")
                .tag("db", dbType)
                .description("Backup duration in milliseconds")
                .register(registry)
                .record(Duration.ofMillis(durationMs));
    }
}
