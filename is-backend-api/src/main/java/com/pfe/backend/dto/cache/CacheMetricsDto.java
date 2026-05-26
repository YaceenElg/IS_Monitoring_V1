package com.pfe.backend.dto.cache;

public record CacheMetricsDto(
        long cacheHits,
        long cacheMisses,
        int cacheSize,
        double hitRatePercent
) {
}
