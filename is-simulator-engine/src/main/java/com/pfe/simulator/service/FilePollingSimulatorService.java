package com.pfe.simulator.service;

import com.pfe.simulator.model.FilePollingMetric;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class FilePollingSimulatorService {

    private static final String LISTENER_NAME = "FilePollingListener_IN";
    private static final int POLLING_INTERVAL_SECONDS = 30;
    private static final int MIN_PROCESSED = 0;
    private static final int MAX_PROCESSED = 50;

    private final Random random = new Random();
    private final AtomicReference<FilePollingMetric> metricRef = new AtomicReference<>(createInitial());

    @Scheduled(fixedRate = 5000)
    public void updateFilePollingMetric() {
        FilePollingMetric previous = metricRef.get();
        FilePollingMetric updated = new FilePollingMetric();
        updated.setListenerName(LISTENER_NAME);
        updated.setStatus(resolveConnectivityStatus());
        updated.setPollingIntervalSeconds(POLLING_INTERVAL_SECONDS);
        updated.setFilesProcessed(
                fluctuateCounter(previous.getFilesProcessed(), MIN_PROCESSED, MAX_PROCESSED, 8));
        updated.setLastPollTimestamp(Instant.now().toString());
        metricRef.set(updated);
    }

    public FilePollingMetric getFilePollingMetric() {
        return metricRef.get();
    }

    private FilePollingMetric createInitial() {
        FilePollingMetric metric = new FilePollingMetric();
        metric.setListenerName(LISTENER_NAME);
        metric.setStatus("CONNECTED");
        metric.setPollingIntervalSeconds(POLLING_INTERVAL_SECONDS);
        metric.setFilesProcessed(random.nextInt(20));
        metric.setLastPollTimestamp(Instant.now().toString());
        return metric;
    }

    private String resolveConnectivityStatus() {
        return random.nextInt(100) < 2 ? "UNREACHABLE" : "CONNECTED";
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
