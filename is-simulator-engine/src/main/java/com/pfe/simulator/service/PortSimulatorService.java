package com.pfe.simulator.service;

import com.pfe.simulator.model.PortMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class PortSimulatorService {

    private static final int PORT = 5555;
    private static final String PROTOCOL = "HTTP";
    private static final int MIN_CONNECTIONS = 0;
    private static final int MAX_CONNECTIONS = 200;
    private static final int MIN_RPM = 200;
    private static final int MAX_RPM = 500;

    private final Random random = new Random();
    private final AtomicReference<PortMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updatePortMetric() {
        PortMetric previous = metricRef.get();
        PortMetric updated = new PortMetric();
        updated.setPort(PORT);
        updated.setProtocol(PROTOCOL);
        updated.setStatus(resolvePortStatus());
        updated.setActiveConnections(
                fluctuateCounter(previous.getActiveConnections(), MIN_CONNECTIONS, MAX_CONNECTIONS, 20));
        updated.setRequestsPerMinute(randomRpm());
        metricRef.set(updated);
    }

    public List<PortMetric> getPortMetrics() {
        return Collections.singletonList(metricRef.get());
    }

    private PortMetric createInitial() {
        PortMetric metric = new PortMetric();
        metric.setPort(PORT);
        metric.setProtocol(PROTOCOL);
        metric.setStatus("RUNNING");
        metric.setActiveConnections(20 + random.nextInt(80));
        metric.setRequestsPerMinute(randomRpm());
        return metric;
    }

    private int randomRpm() {
        return MIN_RPM + random.nextInt(MAX_RPM - MIN_RPM + 1);
    }

    private String resolvePortStatus() {
        return random.nextInt(100) < 95 ? "RUNNING" : "STOPPED";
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
