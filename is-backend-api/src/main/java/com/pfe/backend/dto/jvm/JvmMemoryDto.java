package com.pfe.backend.dto.jvm;

public record JvmMemoryDto(
        long heapUsedBytes,
        long heapMaxBytes,
        double heapUsagePercent,
        long nonHeapUsedBytes,
        long gcCount,
        long gcTimeMs,
        long uptimeSeconds
) {
}
