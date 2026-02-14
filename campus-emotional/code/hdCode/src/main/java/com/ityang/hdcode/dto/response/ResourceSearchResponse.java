package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ResourceSearchResponse {
    private String query;
    private Integer total;
    private Integer page;
    private Integer size;
    private Integer totalPages;

    // 搜索结果
    private List<ResourceCardResponse> resources;

    // 搜索建议
    private List<String> suggestions;

    // 过滤选项
    private Map<String, List<FilterOption>> filters;

    // 地图相关
    private MapBounds mapBounds;
    private List<ResourceCluster> clusters;

    // 统计信息
    private SearchStatistics statistics;

    @Data
    public static class FilterOption {
        private String value;
        private String label;
        private Integer count;
        private Boolean selected;
    }

    @Data
    public static class MapBounds {
        private Double minLat;
        private Double maxLat;
        private Double minLng;
        private Double maxLng;
        private Double centerLat;
        private Double centerLng;
    }

    @Data
    public static class ResourceCluster {
        private Integer count;
        private Double latitude;
        private Double longitude;
        private List<Long> resourceIds;
    }

    @Data
    public static class SearchStatistics {
        private Integer totalResources;
        private Map<String, Integer> typeDistribution;
        private Integer averageDistance;
        private Integer availableCount;
        private Integer hotCount;
    }
}