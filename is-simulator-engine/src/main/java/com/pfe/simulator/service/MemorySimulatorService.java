package com.pfe.simulator.service;

import com.pfe.simulator.model.MemoryMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class MemorySimulatorService {

    private static final long MAX_BYTES = 4_294_967_296L;
    private static final long MIN_USED_BYTES = 256L * 1024L * 1024L;
    private static final long MAX_USED_BYTES = 2048L * 1024L * 1024L;
    private static final int USED_BYTES_DELTA = 80 * 1024 * 1024;

    private final Random random = new Random();
    private final AtomicReference<MemoryMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateMemoryMetric() {
        MemoryMetric previous = metricRef.get();
        MemoryMetric updated = new MemoryMetric();
        long usedBytes = fluctuateLongCounter(previous.getUsedBytes(), MIN_USED_BYTES, MAX_USED_BYTES, USED_BYTES_DELTA);
        long gcCountTotal = previous.getGcCountTotal() + random.nextInt(5);
        updated.setUsedBytes(usedBytes);
        updated.setMaxBytes(MAX_BYTES);
        updated.setUsagePercent(roundTwoDecimals((usedBytes * 100.0) / MAX_BYTES));
        updated.setGcCountTotal(gcCountTotal);
        metricRef.set(updated);
    }

    public MemoryMetric getMemoryMetric() {
        return metricRef.get();
    }

    private MemoryMetric createInitial() {
        MemoryMetric metric = new MemoryMetric();
        long usedBytes = MIN_USED_BYTES + random.nextInt((int) (512L * 1024L * 1024L));
        metric.setUsedBytes(usedBytes);
        metric.setMaxBytes(MAX_BYTES);
        metric.setUsagePercent(roundTwoDecimals((usedBytes * 100.0) / MAX_BYTES));
        metric.setGcCountTotal(1000L + random.nextInt(5000));
        return metric;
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

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
