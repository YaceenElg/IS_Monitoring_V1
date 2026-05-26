package com.pfe.simulator.service;

import com.pfe.simulator.model.PackageMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class PackageSimulatorService {

    private static final int TOTAL_PACKAGES = 12;
    private static final int MIN_ENABLED = 8;
    private static final int MAX_ENABLED = 12;
    private static final int MIN_ERRORS = 0;
    private static final int MAX_ERRORS = 3;
    private static final List<String> TOP_PACKAGES = Collections.unmodifiableList(Arrays.asList(
            "WmPublic",
            "WmIS",
            "WmART"
    ));

    private final Random random = new Random();
    private final AtomicReference<PackageMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updatePackageMetric() {
        PackageMetric previous = metricRef.get();
        PackageMetric updated = new PackageMetric();
        int enabledPackages = fluctuateCounter(previous.getEnabledPackages(), MIN_ENABLED, MAX_ENABLED, 1);
        updated.setTotalPackages(TOTAL_PACKAGES);
        updated.setEnabledPackages(enabledPackages);
        updated.setDisabledPackages(TOTAL_PACKAGES - enabledPackages);
        updated.setPackagesWithErrors(
                fluctuateCounter(previous.getPackagesWithErrors(), MIN_ERRORS, MAX_ERRORS, 1));
        updated.setTopPackages(TOP_PACKAGES);
        metricRef.set(updated);
    }

    public PackageMetric getPackageMetric() {
        return metricRef.get();
    }

    private PackageMetric createInitial() {
        PackageMetric metric = new PackageMetric();
        int enabled = 10 + random.nextInt(3);
        metric.setTotalPackages(TOTAL_PACKAGES);
        metric.setEnabledPackages(enabled);
        metric.setDisabledPackages(TOTAL_PACKAGES - enabled);
        metric.setPackagesWithErrors(random.nextInt(2));
        metric.setTopPackages(TOP_PACKAGES);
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
}
