package com.pfe.simulator.model;

public class PortMetric {

    private int port;
    private String protocol;
    private String status;
    private int activeConnections;
    private int requestsPerMinute;

    public PortMetric() {
    }

    public PortMetric(int port, String protocol, String status, int activeConnections, int requestsPerMinute) {
        this.port = port;
        this.protocol = protocol;
        this.status = status;
        this.activeConnections = activeConnections;
        this.requestsPerMinute = requestsPerMinute;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getActiveConnections() {
        return activeConnections;
    }

    public void setActiveConnections(int activeConnections) {
        this.activeConnections = activeConnections;
    }

    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public void setRequestsPerMinute(int requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }
}
