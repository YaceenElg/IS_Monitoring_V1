package com.pfe.simulator.model;

public class SessionMetric {

    private int activeSessions;
    private int peakSessions;
    private int timedOutSessions;
    private long avgSessionDurationMs;

    public SessionMetric() {
    }

    public SessionMetric(int activeSessions, int peakSessions, int timedOutSessions, long avgSessionDurationMs) {
        this.activeSessions = activeSessions;
        this.peakSessions = peakSessions;
        this.timedOutSessions = timedOutSessions;
        this.avgSessionDurationMs = avgSessionDurationMs;
    }

    public int getActiveSessions() {
        return activeSessions;
    }

    public void setActiveSessions(int activeSessions) {
        this.activeSessions = activeSessions;
    }

    public int getPeakSessions() {
        return peakSessions;
    }

    public void setPeakSessions(int peakSessions) {
        this.peakSessions = peakSessions;
    }

    public int getTimedOutSessions() {
        return timedOutSessions;
    }

    public void setTimedOutSessions(int timedOutSessions) {
        this.timedOutSessions = timedOutSessions;
    }

    public long getAvgSessionDurationMs() {
        return avgSessionDurationMs;
    }

    public void setAvgSessionDurationMs(long avgSessionDurationMs) {
        this.avgSessionDurationMs = avgSessionDurationMs;
    }
}
