package com.pfe.backend.dto.flow;

public record FlowStatsDto(
        long invocationsTotal,
        long invocationsSuccess,
        long invocationsError,
        int currentlyRunning,
        double avgExecutionTimeMs,
        double successRatePercent,
        long maxExecutionTimeMs,
        long minExecutionTimeMs
) {
}
