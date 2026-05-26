package com.pfe.backend.dto;

public class JdbcPoolResponse {

    private JdbcPool jdbc;

    public JdbcPoolResponse() {
    }

    public JdbcPoolResponse(JdbcPool jdbc) {
        this.jdbc = jdbc;
    }

    public JdbcPool getJdbc() {
        return jdbc;
    }

    public void setJdbc(JdbcPool jdbc) {
        this.jdbc = jdbc;
    }

    public static class JdbcPool {
        private String poolName;
        private int activeConnections;
        private int maxConnections;
        private int minConnections;
        private int waitingRequests;
        private double avgResponseTimeMs;

        public JdbcPool() {
        }

        public JdbcPool(String poolName, int activeConnections, int maxConnections, int minConnections,
                        int waitingRequests, double avgResponseTimeMs) {
            this.poolName = poolName;
            this.activeConnections = activeConnections;
            this.maxConnections = maxConnections;
            this.minConnections = minConnections;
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

        public int getMaxConnections() {
            return maxConnections;
        }

        public void setMaxConnections(int maxConnections) {
            this.maxConnections = maxConnections;
        }

        public int getMinConnections() {
            return minConnections;
        }

        public void setMinConnections(int minConnections) {
            this.minConnections = minConnections;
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
}
