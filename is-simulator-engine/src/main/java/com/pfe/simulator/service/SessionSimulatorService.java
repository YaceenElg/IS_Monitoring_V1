package com.pfe.simulator.service;

import com.pfe.simulator.model.SessionMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class SessionSimulatorService {

    private static final int MIN_ACTIVE = 0;
    private static final int MAX_ACTIVE = 500;
    private static final int MIN_TIMED_OUT = 0;
    private static final int MAX_TIMED_OUT = 20;
    private static final long MIN_AVG_DURATION = 500L;
    private static final long MAX_AVG_DURATION = 30000L;

    private final Random random = new Random();
    private final AtomicReference<SessionMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateSessionMetric() {
        SessionMetric previous = metricRef.get();
        SessionMetric updated = new SessionMetric();
        int activeSessions = fluctuateCounter(previous.getActiveSessions(), MIN_ACTIVE, MAX_ACTIVE, 25);
        int peakSessions = Math.max(previous.getPeakSessions(), activeSessions);
        peakSessions = fluctuateCounter(peakSessions, activeSessions, MAX_ACTIVE, 10);
        updated.setActiveSessions(activeSessions);
        updated.setPeakSessions(peakSessions);
        updated.setTimedOutSessions(fluctuateCounter(previous.getTimedOutSessions(), MIN_TIMED_OUT, MAX_TIMED_OUT, 3));
        updated.setAvgSessionDurationMs(
                fluctuateLongCounter(previous.getAvgSessionDurationMs(), MIN_AVG_DURATION, MAX_AVG_DURATION, 1500));
        metricRef.set(updated);
    }

    public SessionMetric getSessionMetric() {
        return metricRef.get();
    }

    private SessionMetric createInitial() {
        SessionMetric metric = new SessionMetric();
        int active = 50 + random.nextInt(150);
        metric.setActiveSessions(active);
        metric.setPeakSessions(active + random.nextInt(50));
        metric.setTimedOutSessions(random.nextInt(5));
        metric.setAvgSessionDurationMs(2000L + random.nextInt(10000));
        return metric;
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

    private long fluctuateLongCounter(long previous, long min, long max, int maxDelta) {
        int delta = random.nextInt(maxDelta * 2 + 1) - maxDelta;
        long value = previous + delta;
        if (value < min) {
            value = min;
        }
        if (value > max) {
            value = max;
        }
        return value;
    }
}
