package com.pfe.simulator.model;

public class MemoryMetric {

    private long usedBytes;
    private long maxBytes;
    private double usagePercent;
    private long gcCountTotal;

    public MemoryMetric() {
    }

    public MemoryMetric(long usedBytes, long maxBytes, double usagePercent, long gcCountTotal) {
        this.usedBytes = usedBytes;
        this.maxBytes = maxBytes;
        this.usagePercent = usagePercent;
        this.gcCountTotal = gcCountTotal;
    }

    public long getUsedBytes() {
        return usedBytes;
    }

    public void setUsedBytes(long usedBytes) {
        this.usedBytes = usedBytes;
    }

    public long getMaxBytes() {
        return maxBytes;
    }

    public void setMaxBytes(long maxBytes) {
        this.maxBytes = maxBytes;
    }

    public double getUsagePercent() {
        return usagePercent;
    }

    public void setUsagePercent(double usagePercent) {
        this.usagePercent = usagePercent;
    }

    public long getGcCountTotal() {
        return gcCountTotal;
    }

    public void setGcCountTotal(long gcCountTotal) {
        this.gcCountTotal = gcCountTotal;
    }
}
