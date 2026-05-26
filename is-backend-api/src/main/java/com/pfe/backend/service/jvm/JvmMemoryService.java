package com.pfe.backend.service.jvm;

import com.pfe.backend.dto.jvm.JvmMemoryDto;
import org.springframework.stereotype.Service;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.RuntimeMXBean;

@Service
public class JvmMemoryService {

    private final MemoryMXBean memoryMxBean = ManagementFactory.getMemoryMXBean();
    private final RuntimeMXBean runtimeMxBean = ManagementFactory.getRuntimeMXBean();

    public synchronized JvmMemoryDto getJvmMemoryDto() {
        MemoryUsage heap = memoryMxBean.getHeapMemoryUsage();
        MemoryUsage nonHeap = memoryMxBean.getNonHeapMemoryUsage();

        long heapUsedBytes = heap.getUsed();
        long heapMaxBytes = heap.getMax() > 0 ? heap.getMax() : Runtime.getRuntime().maxMemory();
        double heapUsagePercent = heapMaxBytes > 0
                ? roundTwoDecimals((heapUsedBytes * 100.0) / heapMaxBytes)
                : 0.0;
        long nonHeapUsedBytes = nonHeap.getUsed();

        long gcCount = 0L;
        long gcTimeMs = 0L;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long count = gcBean.getCollectionCount();
            if (count >= 0) {
                gcCount += count;
            }
            long time = gcBean.getCollectionTime();
            if (time >= 0) {
                gcTimeMs += time;
            }
        }

        long uptimeSeconds = runtimeMxBean.getUptime() / 1000L;

        return new JvmMemoryDto(
                heapUsedBytes,
                heapMaxBytes,
                heapUsagePercent,
                nonHeapUsedBytes,
                gcCount,
                gcTimeMs,
                uptimeSeconds
        );
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
