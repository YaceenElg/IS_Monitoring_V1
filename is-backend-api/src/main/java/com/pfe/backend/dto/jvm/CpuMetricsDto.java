package com.pfe.backend.dto.jvm;

public record CpuMetricsDto(
        double processCpuPercent,
        double systemCpuPercent,
        int availableProcessors
) {
}
