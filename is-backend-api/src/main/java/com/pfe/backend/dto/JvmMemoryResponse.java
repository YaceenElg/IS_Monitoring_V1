package com.pfe.backend.dto;

public class JvmMemoryResponse {

    private JvmMemory jvmMemory;

    public JvmMemoryResponse() {
    }

    public JvmMemoryResponse(JvmMemory jvmMemory) {
        this.jvmMemory = jvmMemory;
    }

    public JvmMemory getJvmMemory() {
        return jvmMemory;
    }

    public void setJvmMemory(JvmMemory jvmMemory) {
        this.jvmMemory = jvmMemory;
    }

    public static class JvmMemory {
        private long heapUsedBytes;
        private long heapMaxBytes;
        private double usagePercent;
        private long gcCount;

        public JvmMemory() {
        }

        public JvmMemory(long heapUsedBytes, long heapMaxBytes, double usagePercent, long gcCount) {
            this.heapUsedBytes = heapUsedBytes;
            this.heapMaxBytes = heapMaxBytes;
            this.usagePercent = usagePercent;
            this.gcCount = gcCount;
        }

        public long getHeapUsedBytes() {
            return heapUsedBytes;
        }

        public void setHeapUsedBytes(long heapUsedBytes) {
            this.heapUsedBytes = heapUsedBytes;
        }

        public long getHeapMaxBytes() {
            return heapMaxBytes;
        }

        public void setHeapMaxBytes(long heapMaxBytes) {
            this.heapMaxBytes = heapMaxBytes;
        }

        public double getUsagePercent() {
            return usagePercent;
        }

        public void setUsagePercent(double usagePercent) {
            this.usagePercent = usagePercent;
        }

        public long getGcCount() {
            return gcCount;
        }

        public void setGcCount(long gcCount) {
            this.gcCount = gcCount;
        }
    }
}
