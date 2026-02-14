package com.ityang.hdcode.dto.request;

import lombok.Data;

@Data
public class ResourceSearchRequest {
    private String query;        // 搜索关键词
    private String userId;       // 用户ID
    private Double latitude;     // 纬度
    private Double longitude;    // 经度
    private Integer radius;      // 搜索半径（米）
    private String resourceType; // 资源类型
    private String[] tags;       // 标签过滤
    private Boolean isAvailable; // 是否可用
    private Integer page = 1;
    private Integer size = 10;
}