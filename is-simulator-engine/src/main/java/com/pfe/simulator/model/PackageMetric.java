package com.pfe.simulator.model;

import java.util.List;

public class PackageMetric {

    private int totalPackages;
    private int enabledPackages;
    private int disabledPackages;
    private int packagesWithErrors;
    private List<String> topPackages;

    public PackageMetric() {
    }

    public PackageMetric(int totalPackages, int enabledPackages, int disabledPackages,
                         int packagesWithErrors, List<String> topPackages) {
        this.totalPackages = totalPackages;
        this.enabledPackages = enabledPackages;
        this.disabledPackages = disabledPackages;
        this.packagesWithErrors = packagesWithErrors;
        this.topPackages = topPackages;
    }

    public int getTotalPackages() {
        return totalPackages;
    }

    public void setTotalPackages(int totalPackages) {
        this.totalPackages = totalPackages;
    }

    public int getEnabledPackages() {
        return enabledPackages;
    }

    public void setEnabledPackages(int enabledPackages) {
        this.enabledPackages = enabledPackages;
    }

    public int getDisabledPackages() {
        return disabledPackages;
    }

    public void setDisabledPackages(int disabledPackages) {
        this.disabledPackages = disabledPackages;
    }

    public int getPackagesWithErrors() {
        return packagesWithErrors;
    }

    public void setPackagesWithErrors(int packagesWithErrors) {
        this.packagesWithErrors = packagesWithErrors;
    }

    public List<String> getTopPackages() {
        return topPackages;
    }

    public void setTopPackages(List<String> topPackages) {
        this.topPackages = topPackages;
    }
}
