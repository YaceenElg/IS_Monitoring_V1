package com.pfe.backend.service.trigger;

import com.pfe.backend.dto.trigger.TriggerMetricsDto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TriggerMetricsService {

    private final AtomicLong triggerExecutions = new AtomicLong(0);
    private final AtomicLong triggerFailures = new AtomicLong(0);
    private final AtomicLong retryDocuments = new AtomicLong(0);
    private final AtomicLong failedDocuments = new AtomicLong(0);

    public synchronized void recordTrigger(boolean success, int retries) {
        triggerExecutions.incrementAndGet();
        if (!success) {
            triggerFailures.incrementAndGet();
            failedDocuments.incrementAndGet();
            if (retries > 0) {
                retryDocuments.addAndGet(retries);
            }
        }
    }

    public synchronized TriggerMetricsDto getTriggerDto() {
        return new TriggerMetricsDto(
                triggerExecutions.get(),
                triggerFailures.get(),
                retryDocuments.get(),
                failedDocuments.get()
        );
    }

    @Scheduled(fixedRate = 8000)
    public void simulateActivity() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        boolean success = random.nextDouble() > 0.05;
        int retries = 0;
        if (!success) {
            retries = 1 + random.nextInt(3);
        }
        recordTrigger(success, retries);
    }
}
