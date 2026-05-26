package com.pfe.backend.service.http;

import com.pfe.backend.dto.http.HttpMetricsDto;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.LongAdder;

@Service
public class HttpMetricsService {

    private static final int RESPONSE_TIME_WINDOW_SIZE = 100;

    private final long startupEpochMs = System.currentTimeMillis();
    private final LongAdder totalRequests = new LongAdder();
    private final LongAdder requests2xx = new LongAdder();
    private final LongAdder requests4xx = new LongAdder();
    private final LongAdder requests5xx = new LongAdder();
    private final LongAdder timeoutCount = new LongAdder();
    private final ConcurrentLinkedQueue<Long> recentResponseTimes = new ConcurrentLinkedQueue<>();

    public void record(int statusCode, long responseTimeMs) {
        totalRequests.increment();
        if (statusCode >= 200 && statusCode < 300) {
            requests2xx.increment();
        } else if (statusCode >= 400 && statusCode < 500) {
            requests4xx.increment();
        } else if (statusCode >= 500 && statusCode < 600) {
            requests5xx.increment();
        }
        if (statusCode == 408 || statusCode == 504) {
            timeoutCount.increment();
        }

        recentResponseTimes.offer(responseTimeMs);
        while (recentResponseTimes.size() > RESPONSE_TIME_WINDOW_SIZE) {
            recentResponseTimes.poll();
        }
    }

    public double getAvgResponseTimeMs() {
        if (recentResponseTimes.isEmpty()) {
            return 0.0;
        }
        long sum = 0L;
        int count = 0;
        for (Long duration : recentResponseTimes) {
            if (duration != null) {
                sum += duration;
                count++;
            }
        }
        if (count == 0) {
            return 0.0;
        }
        return roundTwoDecimals(sum / (double) count);
    }

    public double getRequestsPerSecond() {
        long uptimeSeconds = Math.max(1L, (System.currentTimeMillis() - startupEpochMs) / 1000L);
        return roundTwoDecimals(totalRequests.sum() / (double) uptimeSeconds);
    }

    public HttpMetricsDto getHttpDto() {
        return new HttpMetricsDto(
                totalRequests.sum(),
                getRequestsPerSecond(),
                getAvgResponseTimeMs(),
                requests2xx.sum(),
                requests4xx.sum(),
                requests5xx.sum(),
                timeoutCount.sum()
        );
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
