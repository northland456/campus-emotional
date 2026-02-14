package com.ityang.hdcode.controller;

import com.ityang.hdcode.dto.response.ApiResponse;
import com.ityang.hdcode.service.ExerciseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exercises")
@Api(tags = "微练习管理")
public class ExerciseController {

    @Autowired
    private ExerciseService exerciseService;

    @GetMapping("/daily")
    @ApiOperation("获取每日推荐练习")
    public ApiResponse<?> getDailyExercise(@RequestParam String userId) {
        return ApiResponse.success(exerciseService.getDailyExercise(userId));
    }

    @GetMapping("/recommend")
    @ApiOperation("根据情绪推荐练习")
    public ApiResponse<?> recommendExercises(
            @RequestParam String userId,
            @RequestParam(required = false) String emotion) {
        return ApiResponse.success(
                exerciseService.recommendExercises(userId, emotion));
    }

    @GetMapping("/type/{type}")
    @ApiOperation("按类型获取练习")
    public ApiResponse<?> getExercisesByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(
                exerciseService.getExercisesByType(type, page, size));
    }

    @PostMapping("/complete/{exerciseId}")
    @ApiOperation("标记练习完成")
    public ApiResponse<String> completeExercise(
            @PathVariable Long exerciseId,
            @RequestParam String userId) {
        exerciseService.completeExercise(userId, exerciseId);
        return ApiResponse.success("练习完成");
    }

    @GetMapping("/history/{userId}")
    @ApiOperation("获取练习完成历史")
    public ApiResponse<?> getExerciseHistory(
            @PathVariable String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(
                exerciseService.getExerciseHistory(userId, page, size));
    }
}