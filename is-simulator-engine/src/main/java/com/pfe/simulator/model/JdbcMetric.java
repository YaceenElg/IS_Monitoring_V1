package com.pfe.simulator.model;

public class JdbcMetric {

    private String poolName;
    private int activeConnections;
    private int minPoolSize;
    private int maxPoolSize;
    private int waitingRequests;
    private double avgResponseTimeMs;

    public JdbcMetric() {
    }

    public JdbcMetric(String poolName, int activeConnections, int minPoolSize, int maxPoolSize,
                      int waitingRequests, double avgResponseTimeMs) {
        this.poolName = poolName;
        this.activeConnections = activeConnections;
        this.minPoolSize = minPoolSize;
        this.maxPoolSize = maxPoolSize;
        this.waitingRequests = waitingRequests;
        this.avgResponseTimeMs = avgResponseTimeMs;
    }

    public String getPoolName() {
        return poolName;
    }

    public void setPoolName(String poolName) {
        this.poolName = poolName;
    }

    public int getActiveConnections() {
        return activeConnections;
    }

    public void setActiveConnections(int activeConnections) {
        this.activeConnections = activeConnections;
    }

    public int getMinPoolSize() {
        return minPoolSize;
    }

    public void setMinPoolSize(int minPoolSize) {
        this.minPoolSize = minPoolSize;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public int getWaitingRequests() {
        return waitingRequests;
    }

    public void setWaitingRequests(int waitingRequests) {
        this.waitingRequests = waitingRequests;
    }

    public double getAvgResponseTimeMs() {
        return avgResponseTimeMs;
    }

    public void setAvgResponseTimeMs(double avgResponseTimeMs) {
        this.avgResponseTimeMs = avgResponseTimeMs;
    }
}
