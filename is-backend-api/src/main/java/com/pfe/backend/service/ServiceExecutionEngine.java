package com.pfe.backend.service;

import com.pfe.backend.dto.ExecuteServiceResponse;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ServiceExecutionEngine {

    private static final String SERVICE_NAME = "pub.flow:BAM_AlBarid_Transferts.processPayment";
    private static final double SUCCESS_TARGET = 0.96;

    private final SessionRegistryService sessionRegistryService;
    private final JdbcPoolSimulatorService jdbcPoolSimulatorService;
    private final MeterRegistry meterRegistry;

    private final AtomicLong invocationsTotal = new AtomicLong(0);
    private final AtomicLong invocationsError = new AtomicLong(0);
    private final AtomicLong lastExecutionTimeMs = new AtomicLong(0);

    public ServiceExecutionEngine(SessionRegistryService sessionRegistryService,
                                  JdbcPoolSimulatorService jdbcPoolSimulatorService,
                                  MeterRegistry meterRegistry) {
        this.sessionRegistryService = sessionRegistryService;
        this.jdbcPoolSimulatorService = jdbcPoolSimulatorService;
        this.meterRegistry = meterRegistry;
        meterRegistry.gauge("wm.service.invocations.total", invocationsTotal);
        meterRegistry.gauge("wm.service.invocations.error", invocationsError);
        meterRegistry.gauge("wm.service.execution.last.ms", lastExecutionTimeMs);
    }

    public ExecuteServiceResponse execute() {
        long start = System.nanoTime();
        invocationsTotal.incrementAndGet();

        performLightWorkload();

        long elapsedNanos = System.nanoTime() - start;
        long elapsedMs = Math.max(1L, elapsedNanos / 1_000_000L);
        lastExecutionTimeMs.set(elapsedMs);

        jdbcPoolSimulatorService.acquireConnection(elapsedNanos);

        boolean success = ThreadLocalRandom.current().nextDouble() < SUCCESS_TARGET;
        String sessionId = null;
        String status;

        if (success) {
            status = "SUCCESS";
            sessionId = sessionRegistryService.registerEphemeralFlowSession();
        } else {
            status = "FAILED";
            invocationsError.incrementAndGet();
            meterRegistry.counter("wm.service.audit.errors").increment();
        }

        jdbcPoolSimulatorService.releaseConnection();

        long total = invocationsTotal.get();
        long errors = invocationsError.get();
        long successCount = total - errors;
        double successRate = total == 0
                ? 100.0
                : roundTwo((successCount * 100.0) / total);

        return new ExecuteServiceResponse(
                SERVICE_NAME,
                status,
                elapsedMs,
                total,
                errors,
                successRate,
                sessionId
        );
    }

    public long getInvocationsTotal() {
        return invocationsTotal.get();
    }

    public long getInvocationsError() {
        return invocationsError.get();
    }

    public long getLastExecutionTimeMs() {
        return lastExecutionTimeMs.get();
    }

    public double getSuccessRate() {
        long total = invocationsTotal.get();
        if (total == 0) {
            return 100.0;
        }
        return roundTwo(((total - invocationsError.get()) * 100.0) / total);
    }

    private void performLightWorkload() {
        long checksum = 0L;
        for (int i = 0; i < 50_000; i++) {
            checksum += (i * 31L) ^ (checksum >>> 3);
        }
        if (checksum == Long.MIN_VALUE) {
            Thread.yield();
        }
    }

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
