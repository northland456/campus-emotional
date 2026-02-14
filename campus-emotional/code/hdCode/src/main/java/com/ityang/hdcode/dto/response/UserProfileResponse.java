package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class UserProfileResponse {
    private String userId;
    private String nickname;
    private String avatarUrl;
    private String bio; // 个人简介
    private String motto; // 座右铭

    // 注册信息
    private LocalDateTime registerTime;
    private LocalDateTime lastLogin;
    private Integer continuousLoginDays;

    // 情绪状态
    private BigDecimal emotionScoreAvg;
    private String currentMood;
    private Integer stressLevel;
    private String moodTrend; // 情绪趋势

    // 统计数据
    private UserStatistics statistics;

    // 成就徽章
    private List<AchievementBadge> achievements;

    // 偏好设置
    private UserPreferences preferences;

    // 隐私设置
    private PrivacySettings privacy;

    // 最近活动
    private List<RecentActivity> recentActivities;

    // 好友/社交
    private SocialInfo socialInfo;

    @Data
    public static class UserStatistics {
        private Integer totalMoodRecords;
        private Integer totalEmergencies;
        private Integer totalExercises;
        private Integer totalDialogues;
        private Integer streakDays;
        private Map<String, Integer> moodDistribution;
        private Map<String, Integer> sceneDistribution;
        private Double averageResponseTime;
        private Integer favoriteResources;
    }

    @Data
    public static class AchievementBadge {
        private String id;
        private String name;
        private String description;
        private String icon;
        private LocalDateTime achievedTime;
        private Integer progress; // 进度百分比 0-100
        private Boolean isUnlocked;
    }

    @Data
    public static class UserPreferences {
        private String theme; // light/dark/auto
        private String language;
        private Boolean pushNotifications;
        private Boolean emailNotifications;
        private String exerciseDifficulty; // beginner/intermediate/advanced
        private String preferredExerciseTime; // morning/afternoon/evening
        private List<String> interests;
        private List<String> goals;
    }

    @Data
    public static class PrivacySettings {
        private Boolean shareMoodData;
        private Boolean shareActivityData;
        private Boolean showInLeaderboard;
        private Boolean allowFriendRequests;
        private String visibility; // public/friends/private
    }

    @Data
    public static class RecentActivity {
        private String type; // mood_record/emergency/exercise/dialogue
        private String title;
        private String description;
        private LocalDateTime time;
        private String icon;
        private Map<String, Object> data;
    }

    @Data
    public static class SocialInfo {
        private Integer friendCount;
        private Integer followingCount;
        private Integer followerCount;
        private List<FriendPreview> recentFriends;
        private List<GroupPreview> joinedGroups;
    }

    @Data
    public static class FriendPreview {
        private String userId;
        private String nickname;
        private String avatarUrl;
        private String currentMood;
        private LocalDateTime lastActive;
    }

    @Data
    public static class GroupPreview {
        private String groupId;
        private String name;
        private String description;
        private Integer memberCount;
        private String icon;
    }
}