package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ResourceCardResponse {
    private Long cardId;
    private String resourceType;
    private String title;
    private String subtitle;
    private String description;
    private String locationName;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer distance; // 距离(米)
    private String distanceText; // 格式化距离，如"200m"
    private String openingHours;
    private String contactInfo;
    private String website;
    private String email;

    // 标签和徽章
    private List<String> tags;
    private List<Badge> badges;

    // 操作按钮
    private List<ActionButton> actionButtons;

    // 状态
    private Boolean isAvailable;
    private Boolean isHot;
    private Boolean isFavorite; // 用户是否收藏
    private Integer viewCount;
    private Integer favoriteCount;

    // 评分和评论
    private Double rating;
    private Integer reviewCount;
    private List<ReviewPreview> recentReviews;

    // 相关资源
    private List<RelatedResource> relatedResources;

    // 导航信息
    private String navigationUrl; // 地图导航URL
    private String walkingTime;   // 步行时间
    private String busInfo;       // 公交信息

    @Data
    public static class Badge {
        private String text;
        private String color;
        private String icon;
    }

    @Data
    public static class ActionButton {
        private String type; // navigate/call/favorite/share/book
        private String text;
        private String icon;
        private String url;
        private String action; // 点击动作
    }

    @Data
    public static class ReviewPreview {
        private String username;
        private Integer rating;
        private String comment;
        private String timeAgo; // 如"2天前"
    }

    @Data
    public static class RelatedResource {
        private Long cardId;
        private String title;
        private String resourceType;
        private String distanceText;
        private String reason; // 相关原因
    }
}