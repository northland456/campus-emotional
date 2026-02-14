package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class SystemStatusResponse {
    // 系统概览
    private String version;
    private LocalDateTime startupTime;
    private Long uptimeSeconds;
    private String environment; // dev/test/prod

    // 服务状态
    private Map<String, ServiceStatus> services;

    // 数据库状态
    private DatabaseStatus database;

    // 缓存状态
    private CacheStatus cache;

    // AI服务状态
    private AIStatus aiService;

    // 性能指标
    private PerformanceMetrics performance;

    // 使用统计
    private UsageStatistics usage;

    // 错误和警告
    private List<SystemAlert> alerts;

    @Data
    public static class ServiceStatus {
        private String name;
        private String status; // up/down/degraded
        private String lastCheckTime;
        private Double responseTime;
        private Integer errorCount;
        private String message;
    }

    @Data
    public static class DatabaseStatus {
        private String type;
        private String version;
        private String status;
        private Integer connectionCount;
        private Long queryCount;
        private Double avgQueryTime;
        private List<TableStatus> tables;
    }

    @Data
    public static class TableStatus {
        private String name;
        private Long rowCount;
        private String size;
        private String indexStatus;
    }

    @Data
    public static class CacheStatus {
        private String type;
        private String status;
        private Integer hitRate;
        private Long totalKeys;
        private Long usedMemory;
        private Long maxMemory;
    }

    @Data
    public static class AIStatus {
        private String provider;
        private String status;
        private Double successRate;
        private Double avgResponseTime;
        private Integer quotaUsed;
        private Integer quotaRemaining;
        private String lastError;
    }

    @Data
    public static class PerformanceMetrics {
        private Double cpuUsage;
        private Double memoryUsage;
        private Double diskUsage;
        private Integer activeThreads;
        private Long totalRequests;
        private Double requestsPerSecond;
        private Double errorRate;
    }

    @Data
    public static class UsageStatistics {
        private Integer totalUsers;
        private Integer activeUsers24h;
        private Integer newUsersToday;
        private Long totalDialogues;
        private Long totalMoodRecords;
        private Long totalEmergencies;
        private Map<String, Integer> userDistribution; // 按情绪状态分布
    }

    @Data
    public static class SystemAlert {
        private String level; // info/warning/error/critical
        private String component;
        private String message;
        private LocalDateTime timestamp;
        private String action;
        private Boolean resolved;
    }
}