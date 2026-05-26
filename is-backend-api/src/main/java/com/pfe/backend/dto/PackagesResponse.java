package com.pfe.backend.dto;

import java.util.List;

public class PackagesResponse {

    private List<PackageEntry> packages;

    public PackagesResponse() {
    }

    public PackagesResponse(List<PackageEntry> packages) {
        this.packages = packages;
    }

    public List<PackageEntry> getPackages() {
        return packages;
    }

    public void setPackages(List<PackageEntry> packages) {
        this.packages = packages;
    }

    public static class PackageEntry {
        private String name;
        private String status;

        public PackageEntry() {
        }

        public PackageEntry(String name, String status) {
            this.name = name;
            this.status = status;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
