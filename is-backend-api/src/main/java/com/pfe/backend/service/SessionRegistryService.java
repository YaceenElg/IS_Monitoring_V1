package com.pfe.backend.service;

import com.pfe.backend.dto.SessionsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class SessionRegistryService {

    private static final int DEVELOPER_SESSIONS = 1;
    private static final int ADMINISTRATOR_SESSIONS = 2;

    private final ConcurrentHashMap<String, Instant> activeSessions = new ConcurrentHashMap<>();
    private final AtomicInteger applicationFlowSessions = new AtomicInteger(0);
    private final long ephemeralTtlSeconds;

    public SessionRegistryService(@Value("${wm.sessions.ephemeral-ttl-seconds:45}") long ephemeralTtlSeconds) {
        this.ephemeralTtlSeconds = ephemeralTtlSeconds;
    }

    public String registerEphemeralFlowSession() {
        String sessionId = "WM-FLOW-" + System.nanoTime();
        activeSessions.put(sessionId, Instant.now());
        applicationFlowSessions.incrementAndGet();
        return sessionId;
    }

    public SessionsResponse snapshot() {
        purgeExpiredSessions();
        SessionsResponse.Sessions body = new SessionsResponse.Sessions(
                activeSessions.size(),
                DEVELOPER_SESSIONS,
                ADMINISTRATOR_SESSIONS,
                applicationFlowSessions.get()
        );
        return new SessionsResponse(body);
    }

    public int getActiveSessionMapSize() {
        purgeExpiredSessions();
        return activeSessions.size();
    }

    @Scheduled(fixedRate = 10000)
    public void purgeExpiredSessionsScheduled() {
        purgeExpiredSessions();
    }

    private void purgeExpiredSessions() {
        Instant cutoff = Instant.now().minusSeconds(ephemeralTtlSeconds);
        Iterator<Map.Entry<String, Instant>> iterator = activeSessions.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Instant> entry = iterator.next();
            if (entry.getValue().isBefore(cutoff)) {
                iterator.remove();
            }
        }
    }
}
