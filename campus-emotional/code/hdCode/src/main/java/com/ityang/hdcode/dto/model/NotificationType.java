package com.ityang.hdcode.dto.model;

// 通知类型枚举
public enum NotificationType {
    // 系统通知
    SYSTEM_UPDATE("系统更新"),
    MAINTENANCE("系统维护"),
    NEW_FEATURE("新功能"),

    // 提醒通知
    MOOD_CHECK("情绪检查"),
    EXERCISE_REMINDER("练习提醒"),
    EMERGENCY_FOLLOWUP("急救跟进"),

    // 成就通知
    STREAK_ACHIEVED("连续记录成就"),
    MILESTONE_REACHED("里程碑达成"),
    GOAL_COMPLETED("目标完成"),

    // 预警通知
    MOOD_DROP_DETECTED("情绪下降预警"),
    STRESS_ALERT("压力预警"),
    PATTERN_ALERT("模式预警"),

    // 推荐通知
    EXERCISE_RECOMMENDATION("练习推荐"),
    RESOURCE_RECOMMENDATION("资源推荐"),
    COMMUNITY_EVENT("社区活动"),

    // 社交通知
    FRIEND_REQUEST("好友请求"),
    MESSAGE_RECEIVED("新消息"),
    COMMUNITY_POST("社区动态");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}