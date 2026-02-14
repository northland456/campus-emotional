package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class MoodReviewResponse {
    private String userId;
    private LocalDate weekStart;
    private LocalDate weekEnd;
    private Integer totalDays;
    private Double averageMoodScore;
    private String trend; // improving/stable/declining

    // 情绪分布
    private Map<String, Long> moodDistribution;

    // 高频触发事件
    private List<String> frequentTriggers;

    // 每日亮点
    private List<DayHighlight> highlights;

    // AI生成的洞察
    private String insights;

    // 统计图表数据
    private List<DailyScore> dailyScores;
    private List<MoodTrend> moodTrends;

    // 建议和推荐
    private List<String> recommendations;
    private List<ResourceRecommendation> resourceRecommendations;

    @Data
    public static class DayHighlight {
        private LocalDate date;
        private String moodLabel;
        private String note;
        private String emoji;
    }

    @Data
    public static class DailyScore {
        private LocalDate date;
        private Integer score;
        private String label;
        private String note;
    }

    @Data
    public static class MoodTrend {
        private String period; // morning/afternoon/evening/night
        private Double averageScore;
        private Integer count;
    }

    @Data
    public static class ResourceRecommendation {
        private String type;
        private String title;
        private String description;
        private String reason; // 推荐理由
        private String url;
    }
}
