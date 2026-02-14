package com.ityang.hdcode.controller;

import com.ityang.hdcode.dto.request.EmergencyRequest;
import com.ityang.hdcode.dto.response.ApiResponse;
import com.ityang.hdcode.dto.response.EmergencyResponse;
import com.ityang.hdcode.service.EmergencyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@RequestMapping("/api/v1/emergency")
@Api(tags = "5分钟情绪急救")
@Validated
public class EmergencyController {

    @Autowired
    private EmergencyService emergencyService;

    @PostMapping("/start")
    @ApiOperation("开始5分钟情绪急救")
    public ApiResponse<EmergencyResponse> startEmergency(
            @RequestParam @Valid String userId) {
        EmergencyResponse response = emergencyService.startEmergency(userId);
        return ApiResponse.success(response);
    }

    @PostMapping("/next")
    @ApiOperation("处理急救下一步")
    public ApiResponse<EmergencyResponse> processNextStep(
            @RequestBody @Valid EmergencyRequest request) {
        EmergencyResponse response = emergencyService.processEmergencyStep(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/status/{sessionId}")
    @ApiOperation("获取急救流程状态")
    public ApiResponse<EmergencyResponse> getEmergencyStatus(
            @PathVariable String sessionId) {
        EmergencyResponse response = emergencyService.getEmergencyStatus(sessionId);
        return ApiResponse.success(response);
    }

    @PostMapping("/cancel/{sessionId}")
    @ApiOperation("取消急救流程")
    public ApiResponse<Void> cancelEmergency(@PathVariable String sessionId) {
        emergencyService.cancelEmergency(sessionId);
        return ApiResponse.success(null);
    }

    @GetMapping("/history/{userId}")
    @ApiOperation("获取用户的急救历史")
    public ApiResponse<?> getEmergencyHistory(
            @PathVariable String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(emergencyService.getEmergencyHistory(userId, page, size));
    }
}