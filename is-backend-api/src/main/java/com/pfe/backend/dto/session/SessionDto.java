package com.pfe.backend.dto.session;

public record SessionDto(
        int totalActive,
        long expiredSessions,
        long timeoutCount,
        int fixedDevSessions,
        int fixedAdminSessions
) {
}
