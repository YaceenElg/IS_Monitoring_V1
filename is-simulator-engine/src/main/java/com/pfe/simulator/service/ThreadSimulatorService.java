package com.pfe.simulator.service;

import com.pfe.simulator.model.ThreadMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ThreadSimulatorService {

    private static final int MAX_POOL_SIZE = 200;
    private static final int MIN_ACTIVE = 5;
    private static final int MAX_ACTIVE = 150;
    private static final int MIN_IDLE = 0;
    private static final int MAX_IDLE = 50;
    private static final double MIN_CPU = 0.0;
    private static final double MAX_CPU = 100.0;

    private final Random random = new Random();
    private final AtomicReference<ThreadMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateThreadMetric() {
        ThreadMetric previous = metricRef.get();
        ThreadMetric updated = new ThreadMetric();
        updated.setActiveThreads(fluctuateCounter(previous.getActiveThreads(), MIN_ACTIVE, MAX_ACTIVE, 15));
        updated.setIdleThreads(fluctuateCounter(previous.getIdleThreads(), MIN_IDLE, MAX_IDLE, 8));
        updated.setMaxPoolSize(MAX_POOL_SIZE);
        updated.setCpuUsagePercent(fluctuatePercent(previous.getCpuUsagePercent(), MIN_CPU, MAX_CPU));
        metricRef.set(updated);
    }

    public ThreadMetric getThreadMetric() {
        return metricRef.get();
    }

    private ThreadMetric createInitial() {
        ThreadMetric metric = new ThreadMetric();
        metric.setActiveThreads(40 + random.nextInt(60));
        metric.setIdleThreads(10 + random.nextInt(20));
        metric.setMaxPoolSize(MAX_POOL_SIZE);
        metric.setCpuUsagePercent(roundTwoDecimals(20.0 + random.nextDouble() * 50.0));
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
