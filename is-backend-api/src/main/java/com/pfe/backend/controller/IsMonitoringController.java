package com.pfe.backend.controller;

import com.pfe.backend.dto.PackagesResponse;
import com.pfe.backend.dto.cache.CacheMetricsDto;
import com.pfe.backend.dto.flow.FlowExecutionDto;
import com.pfe.backend.dto.flow.FlowStatsDto;
import com.pfe.backend.dto.http.HttpMetricsDto;
import com.pfe.backend.dto.jdbc.JdbcPoolDto;
import com.pfe.backend.dto.jvm.CpuMetricsDto;
import com.pfe.backend.dto.jvm.JvmMemoryDto;
import com.pfe.backend.dto.jvm.ThreadMetricsDto;
import com.pfe.backend.dto.scheduler.SchedulerMetricsDto;
import com.pfe.backend.dto.session.SessionDto;
import com.pfe.backend.dto.trigger.TriggerMetricsDto;
import com.pfe.backend.service.PackageRegistryService;
import com.pfe.backend.service.cache.CacheMetricsService;
import com.pfe.backend.service.flow.FlowExecutionService;
import com.pfe.backend.service.http.HttpMetricsService;
import com.pfe.backend.service.jdbc.JdbcPoolService;
import com.pfe.backend.service.jvm.CpuMetricsService;
import com.pfe.backend.service.jvm.JvmMemoryService;
import com.pfe.backend.service.jvm.ThreadMetricsService;
import com.pfe.backend.service.scheduler.SchedulerMetricsService;
import com.pfe.backend.service.session.SessionRegistryService;
import com.pfe.backend.service.trigger.TriggerMetricsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/rest/wm/root")
@CrossOrigin(origins = "*")
public class IsMonitoringController {

    private static final String FLOW_SERVICE_NAME = "BAM_AlBarid_Transferts.processPayment";
    private static final double HEAP_DEGRADED_THRESHOLD_PERCENT = 80.0;

    private final JvmMemoryService jvmMemoryService;
    private final CpuMetricsService cpuMetricsService;
    private final ThreadMetricsService threadMetricsService;
    private final HttpMetricsService httpMetricsService;
    private final JdbcPoolService jdbcPoolService;
    private final FlowExecutionService flowExecutionService;
    private final SessionRegistryService sessionRegistryService;
    private final TriggerMetricsService triggerMetricsService;
    private final CacheMetricsService cacheMetricsService;
    private final SchedulerMetricsService schedulerMetricsService;
    private final PackageRegistryService packageRegistryService;

    public IsMonitoringController(JvmMemoryService jvmMemoryService,
                                  CpuMetricsService cpuMetricsService,
                                  ThreadMetricsService threadMetricsService,
                                  HttpMetricsService httpMetricsService,
                                  JdbcPoolService jdbcPoolService,
                                  FlowExecutionService flowExecutionService,
                                  @Qualifier("wmSessionRegistry") SessionRegistryService sessionRegistryService,
                                  TriggerMetricsService triggerMetricsService,
                                  CacheMetricsService cacheMetricsService,
                                  SchedulerMetricsService schedulerMetricsService,
                                  PackageRegistryService packageRegistryService) {
        this.jvmMemoryService = jvmMemoryService;
        this.cpuMetricsService = cpuMetricsService;
        this.threadMetricsService = threadMetricsService;
        this.httpMetricsService = httpMetricsService;
        this.jdbcPoolService = jdbcPoolService;
        this.flowExecutionService = flowExecutionService;
        this.sessionRegistryService = sessionRegistryService;
        this.triggerMetricsService = triggerMetricsService;
        this.cacheMetricsService = cacheMetricsService;
        this.schedulerMetricsService = schedulerMetricsService;
        this.packageRegistryService = packageRegistryService;
    }

    @GetMapping("/server-info/memory")
    public JvmMemoryDto memory() {
        return jvmMemoryService.getJvmMemoryDto();
    }

    @GetMapping("/server-info/cpu")
    public CpuMetricsDto cpu() {
        return cpuMetricsService.getCpuDto();
    }

    @GetMapping("/server-info/threads")
    public ThreadMetricsDto threads() {
        return threadMetricsService.getThreadDto();
    }

    @GetMapping("/server-info/http")
    public HttpMetricsDto http() {
        return httpMetricsService.getHttpDto();
    }

    @GetMapping("/server-info/sessions")
    public SessionDto sessions() {
        return sessionRegistryService.getSessionDto();
    }

    @GetMapping("/resources/jdbc")
    public JdbcPoolDto jdbc() {
        return jdbcPoolService.getJdbcDto();
    }

    @GetMapping("/resources/cache")
    public CacheMetricsDto cache() {
        return cacheMetricsService.getCacheDto();
    }

    @GetMapping("/resources/scheduler")
    public SchedulerMetricsDto scheduler() {
        return schedulerMetricsService.getSchedulerDto();
    }

    @GetMapping("/packages")
    public PackagesResponse packages() {
        return packageRegistryService.getAllPackages();
    }

    @GetMapping("/triggers")
    public TriggerMetricsDto triggers() {
        return triggerMetricsService.getTriggerDto();
    }

    @GetMapping("/flow-stats")
    public FlowStatsDto flowStats() {
        return flowExecutionService.getFlowStatsDto();
    }

    @GetMapping("/execute-service")
    public Map<String, Object> executeService() {
        FlowExecutionDto execution = flowExecutionService.executeFlow(FLOW_SERVICE_NAME);
        String sessionId = sessionRegistryService.createSession();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("execution", execution);
        response.put("sessionId", sessionId);
        return response;
    }

    @GetMapping("/health-overview")
    public Map<String, Object> healthOverview() {
        JvmMemoryDto jvmMemory = jvmMemoryService.getJvmMemoryDto();
        ThreadMetricsDto threads = threadMetricsService.getThreadDto();
        JdbcPoolDto jdbc = jdbcPoolService.getJdbcDto();
        HttpMetricsDto http = httpMetricsService.getHttpDto();

        String jvmStatus = jvmMemory.heapUsagePercent() < HEAP_DEGRADED_THRESHOLD_PERCENT ? "UP" : "DEGRADED";
        String threadsStatus = threads.deadlockedCount() == 0 ? "UP" : "DEGRADED";
        String jdbcStatus = jdbc.waitingRequests() == 0 ? "UP" : "DEGRADED";
        String httpStatus = http.requests5xx() == 0 ? "UP" : "DEGRADED";

        Map<String, String> components = new LinkedHashMap<>();
        components.put("jvm", jvmStatus);
        components.put("threads", threadsStatus);
        components.put("jdbc", jdbcStatus);
        components.put("http", httpStatus);

        String overall = resolveOverallStatus(
                jvmStatus,
                threadsStatus,
                jdbcStatus,
                httpStatus,
                threads.deadlockedCount()
        );

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("components", components);
        payload.put("overall", overall);
        return payload;
    }

    private String resolveOverallStatus(String jvmStatus,
                                        String threadsStatus,
                                        String jdbcStatus,
                                        String httpStatus,
                                        int deadlockedCount) {
        if (deadlockedCount > 0) {
            return "RED";
        }
        boolean allUp = "UP".equals(jvmStatus)
                && "UP".equals(threadsStatus)
                && "UP".equals(jdbcStatus)
                && "UP".equals(httpStatus);
        if (allUp) {
            return "GREEN";
        }
        return "ORANGE";
    }
}
