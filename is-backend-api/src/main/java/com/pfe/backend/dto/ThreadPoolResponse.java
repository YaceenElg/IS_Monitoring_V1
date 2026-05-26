package com.pfe.backend.dto;

public class ThreadPoolResponse {

    private ThreadPool threadPool;

    public ThreadPoolResponse() {
    }

    public ThreadPoolResponse(ThreadPool threadPool) {
        this.threadPool = threadPool;
    }

    public ThreadPool getThreadPool() {
        return threadPool;
    }

    public void setThreadPool(ThreadPool threadPool) {
        this.threadPool = threadPool;
    }

    public static class ThreadPool {
        private int currentActive;
        private int maxConfigured;
        private int peak;
        private int rejected;

        public ThreadPool() {
        }

        public ThreadPool(int currentActive, int maxConfigured, int peak, int rejected) {
            this.currentActive = currentActive;
            this.maxConfigured = maxConfigured;
            this.peak = peak;
            this.rejected = rejected;
        }

        public int getCurrentActive() {
            return currentActive;
        }

        public void setCurrentActive(int currentActive) {
            this.currentActive = currentActive;
        }

        public int getMaxConfigured() {
            return maxConfigured;
        }

        public void setMaxConfigured(int maxConfigured) {
            this.maxConfigured = maxConfigured;
        }

        public int getPeak() {
            return peak;
        }

        public void setPeak(int peak) {
            this.peak = peak;
        }

        public int getRejected() {
            return rejected;
        }

        public void setRejected(int rejected) {
            this.rejected = rejected;
        }
    }
}
