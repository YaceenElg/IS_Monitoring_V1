package com.pfe.simulator.service;

import com.pfe.simulator.model.FlowPerformanceMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class FlowPerformanceSimulatorService {

    private static final String SERVICE_NAME = "pub.flow:WmFlowService";
    private static final double MIN_EXEC_TIME = 50.0;
    private static final double MAX_EXEC_TIME = 5000.0;

    private final Random random = new Random();
    private final AtomicReference<FlowPerformanceMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateFlowPerformanceMetric() {
        FlowPerformanceMetric previous = metricRef.get();
        FlowPerformanceMetric updated = new FlowPerformanceMetric();
        long increment = 1L + random.nextInt(50);
        long invocationsTotal = previous.getInvocationsTotal() + increment;
        double successRatio = 0.90 + random.nextDouble() * 0.10;
        int invocationsSuccess = (int) Math.round(invocationsTotal * successRatio);
        if (invocationsSuccess > invocationsTotal) {
            invocationsSuccess = (int) invocationsTotal;
        }
        int invocationsError = (int) (invocationsTotal - invocationsSuccess);
        double successRate = invocationsTotal == 0
                ? 100.0
                : roundTwoDecimals((invocationsSuccess * 100.0) / invocationsTotal);
        updated.setServiceName(SERVICE_NAME);
        updated.setInvocationsTotal(invocationsTotal);
        updated.setInvocationsSuccess(invocationsSuccess);
        updated.setInvocationsError(invocationsError);
        updated.setAvgExecutionTimeMs(
                fluctuatePercent(previous.getAvgExecutionTimeMs(), MIN_EXEC_TIME, MAX_EXEC_TIME));
        updated.setSuccessRate(successRate);
        metricRef.set(updated);
    }

    public FlowPerformanceMetric getFlowPerformanceMetric() {
        return metricRef.get();
    }

    private FlowPerformanceMetric createInitial() {
        FlowPerformanceMetric metric = new FlowPerformanceMetric();
        long total = 100L + random.nextInt(500);
        int success = (int) Math.round(total * (0.92 + random.nextDouble() * 0.08));
        metric.setServiceName(SERVICE_NAME);
        metric.setInvocationsTotal(total);
        metric.setInvocationsSuccess(success);
        metric.setInvocationsError((int) (total - success));
        metric.setAvgExecutionTimeMs(roundTwoDecimals(200.0 + random.nextDouble() * 800.0));
        metric.setSuccessRate(roundTwoDecimals((success * 100.0) / total));
        return metric;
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
