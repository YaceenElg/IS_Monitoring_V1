package com.pfe.backend.dto.trigger;

public record TriggerMetricsDto(
        long triggerExecutions,
        long triggerFailures,
        long retryDocuments,
        long failedDocuments
) {
}
