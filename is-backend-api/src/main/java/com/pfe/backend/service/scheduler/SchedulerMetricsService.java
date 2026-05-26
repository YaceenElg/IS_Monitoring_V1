package com.pfe.backend.service.scheduler;

import com.pfe.backend.dto.scheduler.SchedulerMetricsDto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SchedulerMetricsService {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final AtomicLong runningJobs = new AtomicLong(0);
    private final AtomicLong failedJobs = new AtomicLong(0);
    private final AtomicLong lastJobDurationMs = new AtomicLong(0);
    private volatile LocalDateTime lastExecutionTime = LocalDateTime.now();

    @Scheduled(fixedRate = 15000)
    public void simulateSchedulerTask() {
        runningJobs.incrementAndGet();
        long startNanos = System.nanoTime();
        try {
            int targetDurationMs = 10 + ThreadLocalRandom.current().nextInt(41);
            performWorkUntilElapsed(startNanos, targetDurationMs);

            long durationMs = Math.max(10L, Math.min(50L, (System.nanoTime() - startNanos) / 1_000_000L));
            lastJobDurationMs.set(durationMs);
            lastExecutionTime = LocalDateTime.now();

            boolean success = ThreadLocalRandom.current().nextDouble() >= 0.02;
            if (!success) {
                failedJobs.incrementAndGet();
            }
        } finally {
            runningJobs.decrementAndGet();
        }
    }

    public synchronized SchedulerMetricsDto getSchedulerDto() {
        LocalDateTime executionTime = lastExecutionTime;
        String formattedTime = executionTime != null
                ? executionTime.format(ISO_FORMATTER)
                : "";
        return new SchedulerMetricsDto(
                runningJobs.get(),
                failedJobs.get(),
                lastJobDurationMs.get(),
                formattedTime
        );
    }

    private void performWorkUntilElapsed(long startNanos, int targetDurationMs) {
        long checksum = 0L;
        while ((System.nanoTime() - startNanos) / 1_000_000L < targetDurationMs) {
            checksum += (checksum ^ 0x9E3779B97L);
        }
        if (checksum == 0L) {
            Thread.yield();
        }
    }
}
