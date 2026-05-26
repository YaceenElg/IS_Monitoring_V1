package com.pfe.backend.service.jvm;

import com.pfe.backend.dto.jvm.ThreadMetricsDto;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

@Service
public class ThreadMetricsService {

    private final ThreadMXBean threadMxBean = ManagementFactory.getThreadMXBean();

    public synchronized ThreadMetricsDto getThreadDto() {
        int activeThreads = threadMxBean.getThreadCount();
        int peakThreads = threadMxBean.getPeakThreadCount();

        int blockedThreads = 0;
        int waitingThreads = 0;
        long[] threadIds = threadMxBean.getAllThreadIds();
        if (threadIds != null && threadIds.length > 0) {
            ThreadInfo[] threadInfos = threadMxBean.getThreadInfo(threadIds);
            if (threadInfos != null) {
                for (ThreadInfo threadInfo : threadInfos) {
                    if (threadInfo == null) {
                        continue;
                    }
                    Thread.State state = threadInfo.getThreadState();
                    if (state == Thread.State.BLOCKED) {
                        blockedThreads++;
                    } else if (state == Thread.State.WAITING) {
                        waitingThreads++;
                    }
                }
            }
        }

        int deadlockedCount = 0;
        long[] deadlocked = threadMxBean.findDeadlockedThreads();
        if (deadlocked != null) {
            deadlockedCount = deadlocked.length;
        }

        return new ThreadMetricsDto(
                activeThreads,
                peakThreads,
                blockedThreads,
                waitingThreads,
                deadlockedCount
        );
    }
}
