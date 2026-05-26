package com.pfe.simulator.model;

public class FilePollingMetric {

    private String listenerName;
    private String status;
    private int pollingIntervalSeconds;
    private int filesProcessed;
    private String lastPollTimestamp;

    public FilePollingMetric() {
    }

    public FilePollingMetric(String listenerName, String status, int pollingIntervalSeconds,
                             int filesProcessed, String lastPollTimestamp) {
        this.listenerName = listenerName;
        this.status = status;
        this.pollingIntervalSeconds = pollingIntervalSeconds;
        this.filesProcessed = filesProcessed;
        this.lastPollTimestamp = lastPollTimestamp;
    }

    public String getListenerName() {
        return listenerName;
    }

    public void setListenerName(String listenerName) {
        this.listenerName = listenerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPollingIntervalSeconds() {
        return pollingIntervalSeconds;
    }

    public void setPollingIntervalSeconds(int pollingIntervalSeconds) {
        this.pollingIntervalSeconds = pollingIntervalSeconds;
    }

    public int getFilesProcessed() {
        return filesProcessed;
    }

    public void setFilesProcessed(int filesProcessed) {
        this.filesProcessed = filesProcessed;
    }

    public String getLastPollTimestamp() {
        return lastPollTimestamp;
    }

    public void setLastPollTimestamp(String lastPollTimestamp) {
        this.lastPollTimestamp = lastPollTimestamp;
    }
}
