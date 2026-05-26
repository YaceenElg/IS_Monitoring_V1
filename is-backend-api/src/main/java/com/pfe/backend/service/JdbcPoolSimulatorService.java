package com.pfe.backend.service;

import com.pfe.backend.dto.JdbcPoolResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

@Service
public class JdbcPoolSimulatorService {

    private static final String POOL_NAME = "ISInternal";

    private final int maxConnections;
    private final int minConnections;
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final LongAdder totalAcquireNanos = new LongAdder();
    private final AtomicLong acquireCount = new AtomicLong(0);

    public JdbcPoolSimulatorService(
            @Value("${wm.jdbc.pool.max-connections:20}") int maxConnections,
            @Value("${wm.jdbc.pool.min-connections:2}") int minConnections) {
        this.maxConnections = maxConnections;
        this.minConnections = minConnections;
    }

    public void acquireConnection(long durationNanos) {
        while (true) {
            int current = activeConnections.get();
            if (current >= maxConnections) {
                return;
            }
            if (activeConnections.compareAndSet(current, current + 1)) {
                totalAcquireNanos.add(durationNanos);
                acquireCount.incrementAndGet();
                return;
            }
        }
    }

    public void releaseConnection() {
        activeConnections.updateAndGet(current -> current > 0 ? current - 1 : 0);
    }

    public JdbcPoolResponse snapshot() {
        int active = activeConnections.get();
        int waiting = active >= maxConnections ? 1 : 0;
        double avgMs = computeAverageResponseTimeMs();

        JdbcPoolResponse.JdbcPool body = new JdbcPoolResponse.JdbcPool(
                POOL_NAME,
                active,
                maxConnections,
                minConnections,
                waiting,
                avgMs
        );
        return new JdbcPoolResponse(body);
    }

    @Scheduled(fixedRate = 15000)
    public void releaseIdleConnections() {
        int current = activeConnections.get();
        if (current > minConnections) {
            activeConnections.updateAndGet(value -> value > minConnections ? value - 1 : value);
        }
    }

    private double computeAverageResponseTimeMs() {
        long count = acquireCount.get();
        if (count == 0) {
            return 0.0;
        }
        return Math.round((totalAcquireNanos.sum() / (double) count) / 1_000_000.0 * 100.0) / 100.0;
    }
}
