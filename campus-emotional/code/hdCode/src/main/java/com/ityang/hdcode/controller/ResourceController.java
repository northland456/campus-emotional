package com.ityang.hdcode.controller;

import com.ityang.hdcode.dto.request.ResourceSearchRequest;
import com.ityang.hdcode.dto.response.ApiResponse;
import com.ityang.hdcode.service.ResourceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@RequestMapping("/api/v1/resources")
@Api(tags = "一站式资源导航")
@Validated
public class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @PostMapping("/search")
    @ApiOperation("智能搜索资源")
    public ApiResponse<?> searchResources(
            @RequestBody @Valid ResourceSearchRequest request) {
        return ApiResponse.success(resourceService.searchResources(request));
    }

    @GetMapping("/nearby")
    @ApiOperation("获取附近资源")
    public ApiResponse<?> getNearbyResources(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "1000") int radius,
            @RequestParam(required = false) String type) {
        return ApiResponse.success(
                resourceService.getNearbyResources(lat, lng, radius, type));
    }

    @GetMapping("/type/{type}")
    @ApiOperation("按类型获取资源")
    public ApiResponse<?> getResourcesByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(
                resourceService.getResourcesByType(type, page, size));
    }

    @GetMapping("/hot")
    @ApiOperation("获取热门资源")
    public ApiResponse<?> getHotResources() {
        return ApiResponse.success(resourceService.getHotResources());
    }

    @GetMapping("/detail/{cardId}")
    @ApiOperation("获取资源详情")
    public ApiResponse<?> getResourceDetail(@PathVariable Long cardId) {
        return ApiResponse.success(resourceService.getResourceDetail(cardId));
    }

    @PostMapping("/recommend")
    @ApiOperation("智能推荐资源")
    public ApiResponse<?> recommendResources(
            @RequestParam String userId,
            @RequestParam(required = false) String context) {
        return ApiResponse.success(
                resourceService.recommendResources(userId, context));
    }
}