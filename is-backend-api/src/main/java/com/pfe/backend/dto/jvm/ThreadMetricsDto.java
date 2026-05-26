package com.pfe.backend.dto.jvm;

public record ThreadMetricsDto(
        int activeThreads,
        int peakThreads,
        int blockedThreads,
        int waitingThreads,
        int deadlockedCount
) {
}
