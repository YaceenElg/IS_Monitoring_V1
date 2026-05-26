package com.pfe.backend.dto.scheduler;

public record SchedulerMetricsDto(
        long runningJobs,
        long failedJobs,
        long lastJobDurationMs,
        String lastExecutionTime
) {
}
