package com.ityang.hdcode.service;

import com.ityang.hdcode.dto.request.ResourceSearchRequest;

public interface ResourceService {
    /**
     * 智能搜索资源
     */
    Object searchResources(ResourceSearchRequest request);

    /**
     * 获取附近资源
     */
    Object getNearbyResources(double lat, double lng, int radius, String type);

    /**
     * 按类型获取资源
     */
    Object getResourcesByType(String type, int page, int size);

    /**
     * 获取热门资源
     */
    Object getHotResources();

    /**
     * 获取资源详情
     */
    Object getResourceDetail(Long cardId);

    /**
     * 智能推荐资源
     */
    Object recommendResources(String userId, String context);
}
