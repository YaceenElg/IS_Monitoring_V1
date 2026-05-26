package com.pfe.backend.filter;

import com.pfe.backend.service.http.HttpMetricsService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
public class HttpMetricsFilter implements Filter {

    private final HttpMetricsService httpMetricsService;

    public HttpMetricsFilter(HttpMetricsService httpMetricsService) {
        this.httpMetricsService = httpMetricsService;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        long startNanos = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000L);
            int statusCode = HttpServletResponse.SC_OK;
            if (response instanceof HttpServletResponse httpResponse) {
                statusCode = httpResponse.getStatus();
            }
            httpMetricsService.record(statusCode, durationMs);
        }
    }
}
