package com.pfe.backend.dto.http;

public record HttpMetricsDto(
        long totalRequests,
        double requestsPerSecond,
        double avgResponseTimeMs,
        long requests2xx,
        long requests4xx,
        long requests5xx,
        long timeoutCount
) {
}
