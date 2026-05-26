package com.pfe.backend.dto.flow;

public record FlowExecutionDto(
        String serviceName,
        String status,
        long durationMs,
        long invocationsTotal,
        int currentlyRunning
) {
}
