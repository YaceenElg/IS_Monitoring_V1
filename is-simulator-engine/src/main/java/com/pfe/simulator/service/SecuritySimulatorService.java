package com.pfe.simulator.service;

import com.pfe.simulator.model.SecurityMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class SecuritySimulatorService {

    private static final String[] SECURITY_EVENTS = {
            "LOGIN_FAILED",
            "IP_BLOCKED",
            "SESSION_EXPIRED",
            "NONE"
    };
    private static final int MIN_FAILED_LOGINS = 0;
    private static final int MAX_FAILED_LOGINS = 20;
    private static final int MIN_ADMIN_SESSIONS = 0;
    private static final int MAX_ADMIN_SESSIONS = 5;
    private static final int MIN_BLOCKED_IPS = 0;
    private static final int MAX_BLOCKED_IPS = 10;

    private final Random random = new Random();
    private final AtomicReference<SecurityMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateSecurityMetric() {
        SecurityMetric previous = metricRef.get();
        SecurityMetric updated = new SecurityMetric();
        updated.setFailedLoginAttempts(
                fluctuateCounter(previous.getFailedLoginAttempts(), MIN_FAILED_LOGINS, MAX_FAILED_LOGINS, 3));
        updated.setActiveAdminSessions(
                fluctuateCounter(previous.getActiveAdminSessions(), MIN_ADMIN_SESSIONS, MAX_ADMIN_SESSIONS, 1));
        updated.setBlockedIPs(
                fluctuateCounter(previous.getBlockedIPs(), MIN_BLOCKED_IPS, MAX_BLOCKED_IPS, 2));
        updated.setLastSecurityEvent(resolveSecurityEvent());
        updated.setEventTimestamp(Instant.now().toString());
        metricRef.set(updated);
    }

    public SecurityMetric getSecurityMetric() {
        return metricRef.get();
    }

    private SecurityMetric createInitial() {
        SecurityMetric metric = new SecurityMetric();
        metric.setFailedLoginAttempts(random.nextInt(5));
        metric.setActiveAdminSessions(random.nextInt(3));
        metric.setBlockedIPs(random.nextInt(4));
        metric.setLastSecurityEvent(resolveSecurityEvent());
        metric.setEventTimestamp(Instant.now().toString());
        return metric;
    }

    private String resolveSecurityEvent() {
        return SECURITY_EVENTS[random.nextInt(SECURITY_EVENTS.length)];
    }

    private int fluctuateCounter(int previous, int min, int max, int maxDelta) {
        int delta = random.nextInt(maxDelta * 2 + 1) - maxDelta;
        int value = previous + delta;
        if (value < min) {
            value = min;
        }
        if (value > max) {
            value = max;
        }
        return value;
    }
}
