package com.pfe.backend.service;

import com.pfe.backend.dto.JvmMemoryResponse;
import com.pfe.backend.dto.ThreadPoolResponse;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;

@Service
public class JvmMetricsService {

    private final MemoryMXBean memoryMxBean = ManagementFactory.getMemoryMXBean();
    private final ThreadMXBean threadMxBean = ManagementFactory.getThreadMXBean();
    private final int tomcatMaxThreads;
    private final MeterRegistry meterRegistry;

    public JvmMetricsService(@Value("${server.tomcat.threads.max:200}") int tomcatMaxThreads,
                             MeterRegistry meterRegistry) {
        this.tomcatMaxThreads = tomcatMaxThreads;
        this.meterRegistry = meterRegistry;
    }

    public JvmMemoryResponse captureMemory() {
        long heapUsed = memoryMxBean.getHeapMemoryUsage().getUsed();
        long heapMax = memoryMxBean.getHeapMemoryUsage().getMax();
        if (heapMax <= 0) {
            heapMax = Runtime.getRuntime().maxMemory();
        }
        double usagePercent = heapMax > 0
                ? roundTwo((heapUsed * 100.0) / heapMax)
                : 0.0;
        long gcCount = sumGcCollections();

        meterRegistry.gauge("wm.jvm.heap.used.bytes", heapUsed);
        meterRegistry.gauge("wm.jvm.heap.max.bytes", heapMax);

        JvmMemoryResponse.JvmMemory body = new JvmMemoryResponse.JvmMemory(
                heapUsed,
                heapMax,
                usagePercent,
                gcCount
        );
        return new JvmMemoryResponse(body);
    }

    public ThreadPoolResponse captureThreads() {
        int currentActive = threadMxBean.getThreadCount();
        int peak = threadMxBean.getPeakThreadCount();

        meterRegistry.gauge("wm.tomcat.threads.active", currentActive);
        meterRegistry.gauge("wm.tomcat.threads.peak", peak);

        ThreadPoolResponse.ThreadPool body = new ThreadPoolResponse.ThreadPool(
                currentActive,
                tomcatMaxThreads,
                peak,
                0
        );
        return new ThreadPoolResponse(body);
    }

    private long sumGcCollections() {
        long total = 0L;
        for (GarbageCollectorMXBean gcBean : ManagementFactory.getGarbageCollectorMXBeans()) {
            long count = gcBean.getCollectionCount();
            if (count >= 0) {
                total += count;
            }
        }
        return total;
    }

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
