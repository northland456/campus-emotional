package com.ityang.hdcode.dto.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class Notification {
    private String id;
    private String userId;
    private String type; // system/reminder/achievement/alert/recommendation
    private String category; // mood/exercise/emergency/resource

    // 内容
    private String title;
    private String message;
    private String imageUrl;
    private String icon;

    // 动作
    private String actionType; // navigate/open_url/custom
    private String actionUrl;
    private Map<String, Object> actionData;

    // 元数据
    private LocalDateTime sendTime;
    private LocalDateTime readTime;
    private LocalDateTime actionTime;
    private Integer priority; // 1-5

    // 状态
    private Boolean isRead;
    private Boolean isActioned;
    private Boolean isArchived;

    // 来源
    private String source; // system/ai/user_generated
    private String sourceId;

    // 个性化
    private String personalizationLevel; // generic/personalized/highly_personalized
    private Map<String, Object> personalizationData;

    // 跟踪
    private Integer clickCount;
    private String campaignId;
    private String variant;
}

