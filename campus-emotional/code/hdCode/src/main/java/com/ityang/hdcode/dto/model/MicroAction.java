package com.ityang.hdcode.dto.model;

import lombok.Data;

import java.util.List;

@Data
public class MicroAction {
    private String id;
    private String title;
    private String description;
    private String detailedInstructions;
    private Integer estimatedMinutes;
    private String type; // breathing/writing/movement/mindfulness/connection

    // 资源相关
    private String icon;
    private String imageUrl;
    private String videoUrl;
    private String audioGuideUrl;

    // 科学依据
    private String scientificBasis;
    private List<String> benefits;

    // 适用性
    private List<String> suitableFor; // 适用场景/情绪
    private String difficulty;        // easy/medium/hard
    private String environment;       // indoor/outdoor/anywhere

    // 跟踪和反馈
    private Boolean isCompleted;
    private String completionTime;
    private String userFeedback;
    private Integer effectivenessRating; // 1-5

    // 社交分享
    private Boolean canShare;
    private String shareText;
    private String shareImage;
}

