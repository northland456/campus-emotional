package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class DailyReportResponse {
    private LocalDate date;
    private String dayOfWeek;
    private String weather; // 模拟天气影响

    // 情绪总结
    private Integer moodScore;
    private String moodLabel;
    private String moodNote;
    private String moodEmoji;

    // 活动记录
    private List<DailyActivity> activities;

    // 统计概览
    private DailyStatistics statistics;

    // 洞察和建议
    private List<Insight> insights;
    private List<Recommendation> recommendations;

    // 明日展望
    private TomorrowPreview tomorrow;

    // 分享内容
    private ShareContent shareContent;

    @Data
    public static class DailyActivity {
        private String type; // exercise/dialogue/emergency/resource
        private String title;
        private String time;
        private String duration;
        private String result;
        private String icon;
    }

    @Data
    public static class DailyStatistics {
        private Integer totalActivities;
        private Integer positiveActivities;
        private Integer stressLevel;
        private String productivityScore; // 高/中/低
        private String socialInteraction; // 多/中/少
        private String sleepQuality;      // 好/中/差
        private String exerciseLevel;     // 充分/一般/不足
    }

    @Data
    public static class Insight {
        private String type; // pattern/achievement/improvement
        private String title;
        private String description;
        private String icon;
        private String color;
    }

    @Data
    public static class Recommendation {
        private String area; // mood/exercise/sleep/social
        private String suggestion;
        private String reason;
        private String action;
        private Integer priority; // 1-5
    }

    @Data
    public static class TomorrowPreview {
        private String focusArea;
        private List<String> goals;
        private String motivationalQuote;
        private List<PlannedActivity> plannedActivities;
    }

    @Data
    public static class PlannedActivity {
        private String time;
        private String activity;
        private String duration;
    }

    @Data
    public static class ShareContent {
        private String text;
        private String imageUrl;
        private List<String> hashtags;
        private Boolean includeStatistics;
        private Boolean includeInsights;
    }
}