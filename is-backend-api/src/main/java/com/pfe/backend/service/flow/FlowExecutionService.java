package com.pfe.backend.service.flow;

import com.pfe.backend.dto.flow.FlowExecutionDto;
import com.pfe.backend.dto.flow.FlowStatsDto;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

@Service
public class FlowExecutionService {

    private final AtomicLong invocationsTotal = new AtomicLong(0);
    private final AtomicLong invocationsSuccess = new AtomicLong(0);
    private final AtomicLong invocationsError = new AtomicLong(0);
    private final AtomicLong currentlyRunning = new AtomicLong(0);
    private final LongAdder totalExecutionTimeMs = new LongAdder();
    private final AtomicLong maxExecutionTimeMs = new AtomicLong(0);
    private final AtomicLong minExecutionTimeMs = new AtomicLong(Long.MAX_VALUE);

    public synchronized FlowExecutionDto executeFlow(String serviceName) {
        currentlyRunning.incrementAndGet();
        long startNanos = System.nanoTime();
        try {
            int iterations = 30_000 + java.util.concurrent.ThreadLocalRandom.current().nextInt(20_001);
            performCpuWork(iterations);

            long durationMs = Math.max(1L, (System.nanoTime() - startNanos) / 1_000_000L);
            boolean success = java.util.concurrent.ThreadLocalRandom.current().nextDouble() < 0.96;

            invocationsTotal.incrementAndGet();
            if (success) {
                invocationsSuccess.incrementAndGet();
            } else {
                invocationsError.incrementAndGet();
            }

            totalExecutionTimeMs.add(durationMs);
            updateMinMax(durationMs);

            String status = success ? "SUCCESS" : "FAILED";
            return new FlowExecutionDto(
                    serviceName,
                    status,
                    durationMs,
                    invocationsTotal.get(),
                    (int) currentlyRunning.get()
            );
        } finally {
            currentlyRunning.decrementAndGet();
        }
    }

    public synchronized FlowStatsDto getFlowStatsDto() {
        long total = invocationsTotal.get();
        long success = invocationsSuccess.get();
        long errors = invocationsError.get();
        double avgMs = total == 0
                ? 0.0
                : roundTwo(totalExecutionTimeMs.sum() / (double) total);
        double successRatePercent = total == 0
                ? 100.0
                : roundTwo((success * 100.0) / total);
        long minMs = minExecutionTimeMs.get() == Long.MAX_VALUE ? 0L : minExecutionTimeMs.get();

        return new FlowStatsDto(
                total,
                success,
                errors,
                (int) currentlyRunning.get(),
                avgMs,
                successRatePercent,
                maxExecutionTimeMs.get(),
                minMs
        );
    }

    private void updateMinMax(long durationMs) {
        maxExecutionTimeMs.updateAndGet(current -> Math.max(current, durationMs));
        minExecutionTimeMs.updateAndGet(current -> Math.min(current, durationMs));
    }

    private void performCpuWork(int iterations) {
        long checksum = 0L;
        for (int i = 0; i < iterations; i++) {
            checksum += (i * 37L) ^ (checksum >>> 2);
        }
        if (checksum == Long.MIN_VALUE) {
            Thread.yield();
        }
    }

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
