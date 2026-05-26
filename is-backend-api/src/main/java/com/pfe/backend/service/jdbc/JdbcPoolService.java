package com.pfe.backend.service.jdbc;

import com.pfe.backend.dto.jdbc.JdbcPoolDto;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@Service
public class JdbcPoolService {

    private static final String POOL_NAME = "ISInternal";
    private static final String PING_QUERY = "SELECT 1";

    private final DataSource dataSource;

    public JdbcPoolService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public JdbcPoolDto getJdbcDto() {
        if (dataSource instanceof HikariDataSource hikariDataSource) {
            return buildFromHikari(hikariDataSource);
        }
        return new JdbcPoolDto(POOL_NAME, 0, 0, 0, 0, 0.0);
    }

    private JdbcPoolDto buildFromHikari(HikariDataSource hikariDataSource) {
        int activeConnections = 0;
        int idleConnections = 0;
        int waitingRequests = 0;
        int maxConnections = hikariDataSource.getMaximumPoolSize();

        HikariPoolMXBean poolMxBean = hikariDataSource.getHikariPoolMXBean();
        if (poolMxBean != null) {
            activeConnections = poolMxBean.getActiveConnections();
            idleConnections = poolMxBean.getIdleConnections();
            waitingRequests = poolMxBean.getThreadsAwaitingConnection();
        }

        double avgResponseTimeMs = measurePingLatencyMs();

        return new JdbcPoolDto(
                POOL_NAME,
                activeConnections,
                idleConnections,
                maxConnections,
                waitingRequests,
                avgResponseTimeMs
        );
    }

    private double measurePingLatencyMs() {
        long startNanos = System.nanoTime();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(PING_QUERY)) {
            if (resultSet.next()) {
                resultSet.getInt(1);
            }
            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
            return roundTwoDecimals(Math.max(0L, elapsedMs));
        } catch (Exception ignored) {
            return 0.0;
        }
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
