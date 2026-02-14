package com.ityang.hdcode.controller;

import com.ityang.hdcode.dto.request.MoodRecordRequest;
import com.ityang.hdcode.dto.response.ApiResponse;
import com.ityang.hdcode.dto.response.MoodReviewResponse;
import com.ityang.hdcode.service.MoodDiaryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import javax.validation.Valid;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/mood")
@Api(tags = "情绪日记")
@Validated
public class MoodDiaryController {

    @Autowired
    private MoodDiaryService moodDiaryService;

    @PostMapping("/record")
    @ApiOperation("记录情绪日记")
    public ApiResponse<String> recordMood(
            @RequestBody @Valid MoodRecordRequest request) {
        moodDiaryService.saveMoodRecord(request);
        return ApiResponse.success("心情记录成功");
    }

    @GetMapping("/today/{userId}")
    @ApiOperation("获取今日情绪记录")
    public ApiResponse<?> getTodayMood(@PathVariable String userId) {
        return ApiResponse.success(moodDiaryService.getTodayMood(userId));
    }

    @GetMapping("/weekly/{userId}")
    @ApiOperation("获取本周情绪回顾")
    public ApiResponse<MoodReviewResponse> getWeeklyReview(
            @PathVariable String userId) {
        MoodReviewResponse review = moodDiaryService.getWeeklyReview(userId);
        return ApiResponse.success(review);
    }

    @GetMapping("/history/{userId}")
    @ApiOperation("获取情绪历史记录")
    public ApiResponse<?> getMoodHistory(
            @PathVariable String userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.success(
                moodDiaryService.getMoodHistory(userId, startDate, endDate, page, size));
    }

    @GetMapping("/stats/{userId}")
    @ApiOperation("获取情绪统计数据")
    public ApiResponse<?> getMoodStats(
            @PathVariable String userId,
            @RequestParam(defaultValue = "30") int days) {
        return ApiResponse.success(moodDiaryService.getMoodStatistics(userId, days));
    }

    @PostMapping("/sync/{userId}")
    @ApiOperation("同步离线情绪记录")
    public ApiResponse<String> syncOfflineRecords(
            @PathVariable String userId,
            @RequestBody @Valid MoodRecordRequest[] records) {
        moodDiaryService.syncOfflineRecords(userId, records);
        return ApiResponse.success("同步成功");
    }
}
