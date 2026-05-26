package com.pfe.backend.dto.jdbc;

public record JdbcPoolDto(
        String poolName,
        int activeConnections,
        int idleConnections,
        int maxConnections,
        int waitingRequests,
        double avgResponseTimeMs
) {
}
