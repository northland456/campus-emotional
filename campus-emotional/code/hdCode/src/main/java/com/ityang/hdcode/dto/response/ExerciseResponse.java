package com.ityang.hdcode.dto.response;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ExerciseResponse {
    private Long exerciseId;
    private String exerciseType; // mindfulness/breathing/cognitive/behavioral
    private String title;
    private String description;
    private String content;
    private String audioUrl;     // 音频指导URL
    private String videoUrl;     // 视频指导URL
    private String imageUrl;     // 引导图片URL

    // 时间信息
    private Integer estimatedMinutes;
    private String bestTime;     // 最佳练习时间
    private String frequency;    // 建议频率

    // 难度和适用性
    private Integer difficultyLevel; // 1-5
    private List<String> suitableScenes;
    private List<String> suitableMoods;
    private List<String> benefits;    // 益处列表

    // 互动数据
    private Integer likeCount;
    private Integer completedCount;
    private Integer saveCount;
    private Double averageRating;
    private Integer ratingCount;

    // 用户相关状态
    private Boolean isLiked;
    private Boolean isSaved;
    private Boolean isCompleted;
    private LocalDateTime lastCompleted;
    private Integer personalCompletionCount;

    // 引导步骤
    private List<ExerciseStep> steps;

    // 科学依据
    private String scientificBasis;
    private List<String> researchReferences;

    // 相关推荐
    private List<RelatedExercise> relatedExercises;

    // 进度跟踪
    private ProgressTracking progressTracking;

    @Data
    public static class ExerciseStep {
        private Integer stepNumber;
        private String title;
        private String instruction;
        private Integer durationSeconds;
        private String tip;
        private String imageUrl;
        private String audioUrl;
    }

    @Data
    public static class RelatedExercise {
        private Long exerciseId;
        private String title;
        private String exerciseType;
        private Integer estimatedMinutes;
        private String reason; // 推荐原因
    }

    @Data
    public static class ProgressTracking {
        private Integer totalSessions;
        private Integer currentStreak;
        private Integer longestStreak;
        private Map<String, Integer> weeklyCompletion; // 周完成统计
        private List<SessionRecord> recentSessions;
    }

    @Data
    public static class SessionRecord {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer actualMinutes;
        private String feedback;
        private Integer moodBefore;
        private Integer moodAfter;
    }
}