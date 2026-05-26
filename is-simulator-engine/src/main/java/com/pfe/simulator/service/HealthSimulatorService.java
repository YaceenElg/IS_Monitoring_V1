package com.pfe.simulator.service;

import com.pfe.simulator.model.HealthMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class HealthSimulatorService {

    private static final String SERVER_VERSION = "webMethods IS 10.15";
    private static final int MIN_UPTIME = 0;
    private static final int MAX_UPTIME = 86400;

    private final Random random = new Random();
    private final AtomicReference<HealthMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateHealthMetric() {
        HealthMetric previous = metricRef.get();
        HealthMetric updated = new HealthMetric();
        updated.setStatus(resolveStatus());
        updated.setUptimeSeconds(fluctuateCounter(previous.getUptimeSeconds(), MIN_UPTIME, MAX_UPTIME, 120));
        updated.setServerVersion(SERVER_VERSION);
        updated.setLastCheckTime(Instant.now().toString());
        metricRef.set(updated);
    }

    public HealthMetric getHealthMetric() {
        return metricRef.get();
    }

    private HealthMetric createInitial() {
        HealthMetric metric = new HealthMetric();
        metric.setStatus("GREEN");
        metric.setUptimeSeconds(random.nextInt(MAX_UPTIME / 4));
        metric.setServerVersion(SERVER_VERSION);
        metric.setLastCheckTime(Instant.now().toString());
        return metric;
    }

    private String resolveStatus() {
        int roll = random.nextInt(100);
        if (roll < 70) {
            return "GREEN";
        }
        if (roll < 90) {
            return "ORANGE";
        }
        return "RED";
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
