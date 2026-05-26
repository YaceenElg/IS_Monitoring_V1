package com.pfe.simulator.model;

public class SecurityMetric {

    private int failedLoginAttempts;
    private int activeAdminSessions;
    private int blockedIPs;
    private String lastSecurityEvent;
    private String eventTimestamp;

    public SecurityMetric() {
    }

    public SecurityMetric(int failedLoginAttempts, int activeAdminSessions, int blockedIPs,
                          String lastSecurityEvent, String eventTimestamp) {
        this.failedLoginAttempts = failedLoginAttempts;
        this.activeAdminSessions = activeAdminSessions;
        this.blockedIPs = blockedIPs;
        this.lastSecurityEvent = lastSecurityEvent;
        this.eventTimestamp = eventTimestamp;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public int getActiveAdminSessions() {
        return activeAdminSessions;
    }

    public void setActiveAdminSessions(int activeAdminSessions) {
        this.activeAdminSessions = activeAdminSessions;
    }

    public int getBlockedIPs() {
        return blockedIPs;
    }

    public void setBlockedIPs(int blockedIPs) {
        this.blockedIPs = blockedIPs;
    }

    public String getLastSecurityEvent() {
        return lastSecurityEvent;
    }

    public void setLastSecurityEvent(String lastSecurityEvent) {
        this.lastSecurityEvent = lastSecurityEvent;
    }

    public String getEventTimestamp() {
        return eventTimestamp;
    }

    public void setEventTimestamp(String eventTimestamp) {
        this.eventTimestamp = eventTimestamp;
    }
}
