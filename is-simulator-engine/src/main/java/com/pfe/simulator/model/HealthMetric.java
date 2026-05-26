package com.pfe.simulator.model;

public class HealthMetric {

    private String status;
    private int uptimeSeconds;
    private String serverVersion;
    private String lastCheckTime;

    public HealthMetric() {
    }

    public HealthMetric(String status, int uptimeSeconds, String serverVersion, String lastCheckTime) {
        this.status = status;
        this.uptimeSeconds = uptimeSeconds;
        this.serverVersion = serverVersion;
        this.lastCheckTime = lastCheckTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getUptimeSeconds() {
        return uptimeSeconds;
    }

    public void setUptimeSeconds(int uptimeSeconds) {
        this.uptimeSeconds = uptimeSeconds;
    }

    public String getServerVersion() {
        return serverVersion;
    }

    public void setServerVersion(String serverVersion) {
        this.serverVersion = serverVersion;
    }

    public String getLastCheckTime() {
        return lastCheckTime;
    }

    public void setLastCheckTime(String lastCheckTime) {
        this.lastCheckTime = lastCheckTime;
    }
}
