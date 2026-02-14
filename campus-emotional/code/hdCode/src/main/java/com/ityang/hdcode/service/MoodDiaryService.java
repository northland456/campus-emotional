package com.ityang.hdcode.service;

import com.ityang.hdcode.dto.request.MoodRecordRequest;
import com.ityang.hdcode.dto.response.MoodReviewResponse;

import java.time.LocalDate;

public interface MoodDiaryService {
    /**
     * 保存情绪记录
     */
    void saveMoodRecord(MoodRecordRequest request);

    /**
     * 获取今日情绪记录
     */
    Object getTodayMood(String userId);

    /**
     * 获取本周情绪回顾
     */
    MoodReviewResponse getWeeklyReview(String userId);

    /**
     * 获取情绪历史记录
     */
    Object getMoodHistory(String userId, LocalDate startDate, LocalDate endDate, int page, int size);

    /**
     * 获取情绪统计数据
     */
    Object getMoodStatistics(String userId, int days);

    /**
     * 同步离线情绪记录
     */
    void syncOfflineRecords(String userId, MoodRecordRequest[] records);
}
