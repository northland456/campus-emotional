package com.ityang.hdcode.dto.model;


import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class WeeklyStat {
    private String userId;
    private LocalDate weekStart;
    private LocalDate weekEnd;
    private String weekNumber;

    // 核心统计数据
    private Double averageMoodScore;
    private Integer bestDayScore;
    private Integer worstDayScore;
    private String mostFrequentMood;
    private Integer totalRecords;

    // 趋势分析
    private String trend; // improving/stable/declining
    private Double trendStrength; // 0-1
    private List<TrendPoint> trendPoints;

    // 模式识别
    private Map<String, Pattern> patterns;
    private List<Correlation> correlations;

    // 活动统计
    private ActivityStats activityStats;

    // 成就和里程碑
    private List<Milestone> milestones;

    // 个性化洞察
    private List<Insight> insights;

    // 下周目标
    private List<Goal> nextWeekGoals;

    @Data
    public static class TrendPoint {
        private LocalDate date;
        private Double value;
        private String label;
        private String note;
    }

    @Data
    public static class Pattern {
        private String name;
        private String description;
        private Double confidence;
        private List<String> examples;
        private String recommendation;
    }

    @Data
    public static class Correlation {
        private String factor1;
        private String factor2;
        private Double strength; // -1 to 1
        private String direction; // positive/negative
        private String interpretation;
    }

    @Data
    public static class ActivityStats {
        private Integer emergencyCount;
        private Integer exerciseCount;
        private Integer dialogueCount;
        private Integer resourceViewCount;
        private Map<String, Integer> exerciseTypeDistribution;
    }

    @Data
    public static class Milestone {
        private String type; // streak/achievement/breakthrough
        private String name;
        private String description;
        private LocalDate achievedDate;
        private String icon;
        private String reward; // 虚拟奖励
    }

    @Data
    public static class Insight {
        private String category; // mood/activity/pattern
        private String title;
        private String description;
        private String evidence; // 数据支撑
        private String impact;   // 影响程度
        private String action;   // 建议行动
    }

    @Data
    public static class Goal {
        private String area; // mood/exercise/sleep/social
        private String description;
        private String measure; // 衡量标准
        private Integer targetValue;
        private String motivation;
        private List<String> actionSteps;
    }
}
