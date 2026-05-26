package com.pfe.backend.service.cache;

import com.pfe.backend.dto.cache.CacheMetricsDto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CacheMetricsService {

    private static final int MIN_CACHE_SIZE = 50;
    private static final int MAX_CACHE_SIZE = 500;

    private final AtomicLong cacheHits = new AtomicLong(0);
    private final AtomicLong cacheMisses = new AtomicLong(0);
    private final AtomicInteger cacheSize = new AtomicInteger(200);

    public synchronized void recordAccess(boolean hit) {
        if (hit) {
            cacheHits.incrementAndGet();
        } else {
            cacheMisses.incrementAndGet();
        }
    }

    @Scheduled(fixedRate = 5000)
    public void simulateCacheTraffic() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int loops = 5 + random.nextInt(11);
        for (int i = 0; i < loops; i++) {
            recordAccess(random.nextDouble() < 0.85);
        }
        int delta = random.nextInt(21) - 10;
        cacheSize.updateAndGet(current -> clamp(current + delta, MIN_CACHE_SIZE, MAX_CACHE_SIZE));
    }

    public synchronized CacheMetricsDto getCacheDto() {
        long hits = cacheHits.get();
        long misses = cacheMisses.get();
        long total = hits + misses;
        double hitRate = total == 0
                ? 0.0
                : roundTwo((hits * 100.0) / total);
        return new CacheMetricsDto(
                hits,
                misses,
                cacheSize.get(),
                hitRate
        );
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
