package com.pfe.simulator.model;

public class ThreadMetric {

    private int activeThreads;
    private int idleThreads;
    private int maxPoolSize;
    private double cpuUsagePercent;

    public ThreadMetric() {
    }

    public ThreadMetric(int activeThreads, int idleThreads, int maxPoolSize, double cpuUsagePercent) {
        this.activeThreads = activeThreads;
        this.idleThreads = idleThreads;
        this.maxPoolSize = maxPoolSize;
        this.cpuUsagePercent = cpuUsagePercent;
    }

    public int getActiveThreads() {
        return activeThreads;
    }

    public void setActiveThreads(int activeThreads) {
        this.activeThreads = activeThreads;
    }

    public int getIdleThreads() {
        return idleThreads;
    }

    public void setIdleThreads(int idleThreads) {
        this.idleThreads = idleThreads;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public double getCpuUsagePercent() {
        return cpuUsagePercent;
    }

    public void setCpuUsagePercent(double cpuUsagePercent) {
        this.cpuUsagePercent = cpuUsagePercent;
    }
}
