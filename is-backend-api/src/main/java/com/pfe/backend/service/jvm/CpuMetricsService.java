package com.pfe.backend.service.jvm;

import com.pfe.backend.dto.jvm.CpuMetricsDto;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

@Service
public class CpuMetricsService {

    private final OperatingSystemMXBean operatingSystemMxBean = ManagementFactory.getOperatingSystemMXBean();

    public synchronized CpuMetricsDto getCpuDto() {
        int availableProcessors = operatingSystemMxBean.getAvailableProcessors();

        if (operatingSystemMxBean instanceof com.sun.management.OperatingSystemMXBean sunOsBean) {
            return new CpuMetricsDto(
                    toPercent(sunOsBean.getProcessCpuLoad()),
                    toPercent(sunOsBean.getCpuLoad()),
                    availableProcessors
            );
        }

        return new CpuMetricsDto(-1.0, -1.0, availableProcessors);
    }

    private double toPercent(double load) {
        if (load < 0.0) {
            return -1.0;
        }
        return roundTwoDecimals(load * 100.0);
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
