package com.pfe.simulator.service;

import com.pfe.simulator.model.JdbcMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class JdbcSimulatorService {

    private static final String POOL_NAME = "ISInternal";
    private static final int MIN_POOL_SIZE = 2;
    private static final int MAX_POOL_SIZE = 10;
    private static final int MIN_ACTIVE = 0;
    private static final int MAX_ACTIVE = 20;
    private static final int MIN_WAITING = 0;
    private static final int MAX_WAITING = 5;
    private static final double MIN_RESPONSE = 1.0;
    private static final double MAX_RESPONSE = 500.0;

    private final Random random = new Random();
    private final AtomicReference<JdbcMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateJdbcMetric() {
        JdbcMetric previous = metricRef.get();
        JdbcMetric updated = new JdbcMetric();
        updated.setPoolName(POOL_NAME);
        updated.setActiveConnections(
                fluctuateCounter(previous.getActiveConnections(), MIN_ACTIVE, MAX_ACTIVE, 4));
        updated.setMinPoolSize(MIN_POOL_SIZE);
        updated.setMaxPoolSize(MAX_POOL_SIZE);
        updated.setWaitingRequests(
                fluctuateCounter(previous.getWaitingRequests(), MIN_WAITING, MAX_WAITING, 2));
        updated.setAvgResponseTimeMs(
                fluctuatePercent(previous.getAvgResponseTimeMs(), MIN_RESPONSE, MAX_RESPONSE));
        metricRef.set(updated);
    }

    public JdbcMetric getJdbcMetric() {
        return metricRef.get();
    }

    private JdbcMetric createInitial() {
        JdbcMetric metric = new JdbcMetric();
        metric.setPoolName(POOL_NAME);
        metric.setActiveConnections(3 + random.nextInt(8));
        metric.setMinPoolSize(MIN_POOL_SIZE);
        metric.setMaxPoolSize(MAX_POOL_SIZE);
        metric.setWaitingRequests(random.nextInt(3));
        metric.setAvgResponseTimeMs(roundTwoDecimals(10.0 + random.nextDouble() * 100.0));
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

    private double fluctuatePercent(double base, double min, double max) {
        double noise = random.nextGaussian() * (base * 0.15);
        double value = base + noise;
        if (value < min) {
            value = min;
        }
        if (value > max) {
            value = max;
        }
        return roundTwoDecimals(value);
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
