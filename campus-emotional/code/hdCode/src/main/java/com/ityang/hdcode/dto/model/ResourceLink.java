package com.ityang.hdcode.dto.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResourceLink {
    private String id;
    private String title;
    private String subtitle;
    private String description;
    private String type; // phone/website/workshop/group/lecture/person

    // 联系信息
    private String contact;
    private String phone;
    private String email;
    private String website;
    private String address;

    // 时间信息
    private String availability;
    private String hours;
    private String nextAvailable;

    // 位置信息
    private Double latitude;
    private Double longitude;
    private String distance;
    private String walkingTime;

    // 认证和可靠性
    private Boolean isVerified;
    private String verificationSource;
    private Integer rating;
    private Integer reviewCount;

    // 紧急程度
    private String urgencyLevel; // normal/urgent/critical
    private Boolean is24Hours;
    private Boolean isFree;

    // 用户交互
    private Boolean isSaved;
    private Integer viewCount;
    private LocalDateTime lastAccessed;

    // 相关资源
    private List<ResourceLink> relatedResources;
}

