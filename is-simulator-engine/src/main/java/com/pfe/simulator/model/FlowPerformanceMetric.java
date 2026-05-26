package com.pfe.simulator.model;

public class FlowPerformanceMetric {

    private String serviceName;
    private long invocationsTotal;
    private int invocationsSuccess;
    private int invocationsError;
    private double avgExecutionTimeMs;
    private double successRate;

    public FlowPerformanceMetric() {
    }

    public FlowPerformanceMetric(String serviceName, long invocationsTotal, int invocationsSuccess,
                                 int invocationsError, double avgExecutionTimeMs, double successRate) {
        this.serviceName = serviceName;
        this.invocationsTotal = invocationsTotal;
        this.invocationsSuccess = invocationsSuccess;
        this.invocationsError = invocationsError;
        this.avgExecutionTimeMs = avgExecutionTimeMs;
        this.successRate = successRate;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public long getInvocationsTotal() {
        return invocationsTotal;
    }

    public void setInvocationsTotal(long invocationsTotal) {
        this.invocationsTotal = invocationsTotal;
    }

    public int getInvocationsSuccess() {
        return invocationsSuccess;
    }

    public void setInvocationsSuccess(int invocationsSuccess) {
        this.invocationsSuccess = invocationsSuccess;
    }

    public int getInvocationsError() {
        return invocationsError;
    }

    public void setInvocationsError(int invocationsError) {
        this.invocationsError = invocationsError;
    }

    public double getAvgExecutionTimeMs() {
        return avgExecutionTimeMs;
    }

    public void setAvgExecutionTimeMs(double avgExecutionTimeMs) {
        this.avgExecutionTimeMs = avgExecutionTimeMs;
    }

    public double getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
}
