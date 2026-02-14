package com.ityang.hdcode.dao.dao;

import com.ityang.hdcode.dao.entity.MoodRecord;
import com.ityang.hdcode.dao.mapper.MoodRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class MoodRecordDao {

    @Autowired
    private MoodRecordMapper moodRecordMapper;

    public MoodRecord getTodayMood(String userId) {
        return moodRecordMapper.selectByUserAndDate(userId, LocalDate.now());
    }

    public List<MoodRecord> getRecordsByDateRange(String userId, LocalDate startDate, LocalDate endDate) {
        return moodRecordMapper.selectByDateRange(userId, startDate, endDate);
    }

    public List<Map<String, Object>> getMoodDistribution(String userId, LocalDate startDate) {
        return moodRecordMapper.selectMoodDistribution(userId, startDate);
    }

    public List<Map<String, Object>> getDailyAverageScores(String userId, LocalDate startDate) {
        return moodRecordMapper.selectDailyAverageScores(userId, startDate);
    }

    public int getCurrentStreakDays(String userId) {
        return moodRecordMapper.selectCurrentStreakDays(userId);
    }

    public List<Map<String, Object>> getTopTriggers(String userId, LocalDate startDate, int limit) {
        return moodRecordMapper.selectTopTriggers(userId, startDate, limit);
    }
}