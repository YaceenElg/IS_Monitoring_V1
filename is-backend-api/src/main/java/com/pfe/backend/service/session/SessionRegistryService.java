package com.pfe.backend.service.session;

import com.pfe.backend.dto.session.SessionDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service("wmSessionRegistry")
public class SessionRegistryService {

    private static final int FIXED_DEV_SESSIONS = 1;
    private static final int FIXED_ADMIN_SESSIONS = 2;

    private final ConcurrentHashMap<String, Long> activeSessions = new ConcurrentHashMap<>();
    private final AtomicLong expiredSessions = new AtomicLong(0);
    private final AtomicLong timeoutCount = new AtomicLong(0);
    private final int ttlSeconds;

    public SessionRegistryService(@Value("${wm.sessions.ephemeral-ttl-seconds:45}") int ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        activeSessions.put(sessionId, System.currentTimeMillis());
        return sessionId;
    }

    @Scheduled(fixedRate = 10000)
    public void expireOldSessions() {
        long cutoffEpochMs = System.currentTimeMillis() - (ttlSeconds * 1000L);
        Iterator<Map.Entry<String, Long>> iterator = activeSessions.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();
            if (entry.getValue() < cutoffEpochMs) {
                iterator.remove();
                expiredSessions.incrementAndGet();
                timeoutCount.incrementAndGet();
            }
        }
    }

    public SessionDto getSessionDto() {
        return new SessionDto(
                activeSessions.size(),
                expiredSessions.get(),
                timeoutCount.get(),
                FIXED_DEV_SESSIONS,
                FIXED_ADMIN_SESSIONS
        );
    }
}
