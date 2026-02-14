package com.ityang.hdcode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ityang.hdcode.dao.entity.ResourceCard;
import com.ityang.hdcode.dao.mapper.ResourceCardMapper;
import com.ityang.hdcode.dto.request.ResourceSearchRequest;
import com.ityang.hdcode.service.ResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.Comparator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ResourceServiceImpl implements ResourceService {

    @Autowired
    private ResourceCardMapper resourceCardMapper;

    @Override
    public Object searchResources(ResourceSearchRequest request) {
        QueryWrapper<ResourceCard> query = new QueryWrapper<>();

        // 关键词搜索
        if (request.getQuery() != null && !request.getQuery().isEmpty()) {
            query.and(q -> q
                    .like("title", request.getQuery())
                    .or()
                    .like("description", request.getQuery())
                    .or()
                    .like("subtitle", request.getQuery())
            );
        }

        // 资源类型过滤
        if (request.getResourceType() != null && !request.getResourceType().isEmpty()) {
            query.eq("resource_type", request.getResourceType());
        }

        // 标签过滤
        if (request.getTags() != null && request.getTags().length > 0) {
            for (String tag : request.getTags()) {
                query.like("tags", tag);
            }
        }

        // 可用性过滤
        if (request.getIsAvailable() != null) {
            query.eq("is_available", request.getIsAvailable() ? 1 : 0);
        }

        // 位置过滤（简单距离计算）
        if (request.getLatitude() != null && request.getLongitude() != null) {
            query.orderByAsc("distance");
            // 注意：这里需要实际的距离计算，简化版
        }

        // 热门优先
        query.orderByDesc("is_hot", "view_count");

        Page<ResourceCard> page = new Page<>(request.getPage(), request.getSize());
        Page<ResourceCard> result = resourceCardMapper.selectPage(page, query);

        // 增加查看次数
        result.getRecords().forEach(card -> {
            card.setViewCount(card.getViewCount() + 1);
            resourceCardMapper.updateById(card);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("total", result.getTotal());
        response.put("pages", result.getPages());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        response.put("records", result.getRecords());

        return response;
    }

    @Override
    public Object getNearbyResources(double lat, double lng, int radius, String type) {
        QueryWrapper<ResourceCard> query = new QueryWrapper<>();
        query.eq("is_available", 1);

        if (type != null && !type.isEmpty()) {
            query.eq("resource_type", type);
        }

        // 简单的位置过滤（实际项目应该用GIS功能）
        query.isNotNull("location_lat")
                .isNotNull("location_lng");

        List<ResourceCard> allResources = resourceCardMapper.selectList(query);

        // 计算距离并过滤
        List<ResourceCard> nearbyResources = allResources.stream()
                .filter(resource -> {
                    if (resource.getLocationLat() == null || resource.getLocationLng() == null) {
                        return false;
                    }
                    double distance = calculateDistance(
                            lat, lng,
                            resource.getLocationLat().doubleValue(),
                            resource.getLocationLng().doubleValue()
                    );
                    resource.setDistance((int) distance);
                    return distance <= radius;
                })
                .sorted(Comparator.comparingInt(ResourceCard::getDistance))
                .collect(Collectors.toList());

        // 增加查看次数
        nearbyResources.forEach(card -> {
            card.setViewCount(card.getViewCount() + 1);
            resourceCardMapper.updateById(card);
        });

        Map<String, Object> result = new HashMap<>();
        result.put("center_lat", lat);
        result.put("center_lng", lng);
        result.put("radius", radius);
        result.put("count", nearbyResources.size());
        result.put("resources", nearbyResources);

        return result;
    }

    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        // 简化版距离计算（Haversine公式简化）
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = 6371000 * c; // 地球半径（米）

        return new BigDecimal(distance).setScale(0, RoundingMode.HALF_UP).doubleValue();
    }

    @Override
    public Object getResourcesByType(String type, int page, int size) {
        QueryWrapper<ResourceCard> query = new QueryWrapper<>();
        query.eq("resource_type", type)
                .eq("is_available", 1)
                .orderByDesc("is_hot", "view_count");

        Page<ResourceCard> result = resourceCardMapper.selectPage(new Page<>(page, size), query);

        // 增加查看次数
        result.getRecords().forEach(card -> {
            card.setViewCount(card.getViewCount() + 1);
            resourceCardMapper.updateById(card);
        });

        return result;
    }

    @Override
    public Object getHotResources() {
        QueryWrapper<ResourceCard> query = new QueryWrapper<>();
        query.eq("is_hot", 1)
                .eq("is_available", 1)
                .orderByDesc("view_count")
                .last("LIMIT 10");

        List<ResourceCard> hotResources = resourceCardMapper.selectList(query);

        // 增加查看次数
        hotResources.forEach(card -> {
            card.setViewCount(card.getViewCount() + 1);
            resourceCardMapper.updateById(card);
        });

        return hotResources;
    }

    @Override
    public Object getResourceDetail(Long cardId) {
        ResourceCard resource = resourceCardMapper.selectById(cardId);
        if (resource != null) {
            // 增加查看次数
            resource.setViewCount(resource.getViewCount() + 1);
            resourceCardMapper.updateById(resource);

            // 获取相关推荐
            QueryWrapper<ResourceCard> query = new QueryWrapper<>();
            query.eq("resource_type", resource.getResourceType())
                    .ne("card_id", cardId)
                    .eq("is_available", 1)
                    .orderByDesc("is_hot")
                    .last("LIMIT 3");

            List<ResourceCard> relatedResources = resourceCardMapper.selectList(query);

            Map<String, Object> result = new HashMap<>();
            result.put("resource", resource);
            result.put("related_resources", relatedResources);

            return result;
        }
        return null;
    }

    @Override
    public Object recommendResources(String userId, String context) {
        QueryWrapper<ResourceCard> query = new QueryWrapper<>();
        query.eq("is_available", 1);

        // 根据上下文推荐
        if (context != null && !context.isEmpty()) {
            context = context.toLowerCase();

            if (context.contains("自习") || context.contains("学习") || context.contains("教室")) {
                query.eq("resource_type", "study_room");
            } else if (context.contains("讲座") || context.contains("演讲") || context.contains("活动")) {
                query.eq("resource_type", "lecture");
            } else if (context.contains("心理") || context.contains("咨询") || context.contains("帮助")) {
                query.eq("resource_type", "psychology");
            } else if (context.contains("工作") || context.contains("实习") || context.contains("招聘")) {
                query.eq("resource_type", "career");
            }
        }

        // 热门优先
        query.orderByDesc("is_hot", "view_count")
                .last("LIMIT 5");

        List<ResourceCard> recommendations = resourceCardMapper.selectList(query);

        // 增加查看次数
        recommendations.forEach(card -> {
            card.setViewCount(card.getViewCount() + 1);
            resourceCardMapper.updateById(card);
        });

        Map<String, Object> result = new HashMap<>();
        result.put("recommendations", recommendations);
        result.put("context", context);
        result.put("count", recommendations.size());

        return result;
    }
}
