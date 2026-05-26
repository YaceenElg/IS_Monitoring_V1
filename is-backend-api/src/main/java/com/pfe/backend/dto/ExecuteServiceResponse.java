package com.pfe.backend.dto;

public class ExecuteServiceResponse {

    private String serviceName;
    private String status;
    private long executionTimeMs;
    private long invocationsTotal;
    private long invocationsError;
    private double successRate;
    private String sessionId;

    public ExecuteServiceResponse() {
    }

    public ExecuteServiceResponse(String serviceName, String status, long executionTimeMs,
                                  long invocationsTotal, long invocationsError, double successRate,
                                  String sessionId) {
        this.serviceName = serviceName;
        this.status = status;
        this.executionTimeMs = executionTimeMs;
        this.invocationsTotal = invocationsTotal;
        this.invocationsError = invocationsError;
        this.successRate = successRate;
        this.sessionId = sessionId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public long getInvocationsTotal() {
        return invocationsTotal;
    }

    public void setInvocationsTotal(long invocationsTotal) {
        this.invocationsTotal = invocationsTotal;
    }

    public long getInvocationsError() {
        return invocationsError;
    }

    public void setInvocationsError(long invocationsError) {
        this.invocationsError = invocationsError;
    }

    public double getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
