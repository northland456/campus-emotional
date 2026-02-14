package com.ityang.hdcode.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ityang.hdcode.dao.entity.MoodRecord;
import com.ityang.hdcode.dao.entity.UserInfo;
import com.ityang.hdcode.dao.mapper.MoodRecordMapper;
import com.ityang.hdcode.dao.mapper.UserInfoMapper;
import com.ityang.hdcode.dto.request.MoodRecordRequest;
import com.ityang.hdcode.dto.response.MoodReviewResponse;
import com.ityang.hdcode.service.MoodDiaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MoodDiaryServiceImpl implements MoodDiaryService {

    @Autowired
    private MoodRecordMapper moodRecordMapper;

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Override
    @Transactional
    public void saveMoodRecord(MoodRecordRequest request) {
        LocalDate recordDate = request.getRecordDate() != null ?
                request.getRecordDate() : LocalDate.now();

        // 检查是否已有今日记录
        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", request.getUserId())
                .eq("record_date", recordDate);

        MoodRecord existing = moodRecordMapper.selectOne(query);

        if (existing != null) {
            // 更新现有记录
            existing.setMoodScore(request.getMoodScore());
            existing.setMoodLabel(request.getMoodLabel());
            existing.setMoodNote(request.getMoodNote());
            existing.setTriggerEvent(request.getTriggerEvent());
            existing.setLocation(request.getLocation());
            moodRecordMapper.updateById(existing);
        } else {
            // 创建新记录
            MoodRecord record = new MoodRecord();
            record.setUserId(request.getUserId());
            record.setRecordDate(recordDate);
            record.setRecordTime(LocalDateTime.now());
            record.setMoodScore(request.getMoodScore());
            record.setMoodLabel(request.getMoodLabel());
            record.setMoodNote(request.getMoodNote());
            record.setTriggerEvent(request.getTriggerEvent());
            record.setLocation(request.getLocation());
            record.setIsOffline(request.getIsOffline() ? 1 : 0);
            record.setIsSynced(1);

            moodRecordMapper.insert(record);
        }

        // 更新用户情绪趋势
        updateUserEmotionTrend(request.getUserId());
    }

    @Override
    public Object getTodayMood(String userId) {
        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .eq("record_date", LocalDate.now())
                .orderByDesc("record_time");

        return moodRecordMapper.selectOne(query);
    }

    @Override
    public MoodReviewResponse getWeeklyReview(String userId) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .between("record_date", weekStart, weekEnd)
                .orderByAsc("record_date");

        List<MoodRecord> weekRecords = moodRecordMapper.selectList(query);

        MoodReviewResponse review = new MoodReviewResponse();
        review.setWeekStart(weekStart);
        review.setWeekEnd(weekEnd);
        review.setTotalDays(weekRecords.size());

        // 计算平均情绪
        if (!weekRecords.isEmpty()) {
            double avgScore = weekRecords.stream()
                    .mapToInt(MoodRecord::getMoodScore)
                    .average()
                    .orElse(0.0);
            review.setAverageMoodScore(avgScore);

            // 情绪分布
            Map<String, Long> moodDistribution = weekRecords.stream()
                    .collect(Collectors.groupingBy(MoodRecord::getMoodLabel, Collectors.counting()));
            review.setMoodDistribution(moodDistribution);

            // 高频触发事件
            List<String> triggers = weekRecords.stream()
                    .filter(r -> r.getTriggerEvent() != null && !r.getTriggerEvent().isEmpty())
                    .map(MoodRecord::getTriggerEvent)
                    .distinct()
                    .collect(Collectors.toList());
            review.setFrequentTriggers(triggers);

            // 情绪趋势（改善/稳定/下降）
            if (weekRecords.size() >= 2) {
                int firstScore = weekRecords.get(0).getMoodScore();
                int lastScore = weekRecords.get(weekRecords.size() - 1).getMoodScore();
                String trend = lastScore > firstScore ? "improving" :
                        lastScore < firstScore ? "declining" : "stable";
                review.setTrend(trend);
            }

            // 每日亮点
            List<MoodReviewResponse.DayHighlight> highlights = new ArrayList<>();
            for (MoodRecord record : weekRecords) {
                if (record.getMoodNote() != null && !record.getMoodNote().isEmpty()) {
                    MoodReviewResponse.DayHighlight highlight = new MoodReviewResponse.DayHighlight();
                    highlight.setDate(record.getRecordDate());
                    highlight.setMoodLabel(record.getMoodLabel());
                    highlight.setNote(record.getMoodNote());
                    highlights.add(highlight);
                }
            }
            review.setHighlights(highlights);

            // AI生成的洞察
            review.setInsights(generateWeeklyInsights(weekRecords));
        }

        return review;
    }

    private String generateWeeklyInsights(List<MoodRecord> records) {
        if (records.isEmpty()) {
            return "本周还没有情绪记录，开始记录你的心情吧！";
        }

        // 简单分析
        long goodDays = records.stream()
                .filter(r -> r.getMoodScore() >= 4)
                .count();
        long badDays = records.stream()
                .filter(r -> r.getMoodScore() <= 2)
                .count();

        if (goodDays > badDays) {
            return String.format("本周你有%d天感觉不错，继续保持！试着记录让你开心的瞬间。", goodDays);
        } else if (badDays > goodDays) {
            return String.format("本周你有%d天情绪较低落。建议：1.与朋友聊聊 2.尝试情绪急救 3.记录触发事件", badDays);
        } else {
            return "本周情绪平稳。注意观察什么活动能提升你的心情。";
        }
    }

    @Override
    public Object getMoodHistory(String userId, LocalDate startDate, LocalDate endDate, int page, int size) {
        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .orderByDesc("record_date", "record_time");

        if (startDate != null) {
            query.ge("record_date", startDate);
        }
        if (endDate != null) {
            query.le("record_date", endDate);
        }

        Page<MoodRecord> pageResult = new Page<>(page, size);
        return moodRecordMapper.selectPage(pageResult, query);
    }

    @Override
    public Object getMoodStatistics(String userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .between("record_date", startDate, endDate);

        List<MoodRecord> records = moodRecordMapper.selectList(query);

        Map<String, Object> stats = new HashMap<>();
        stats.put("period", days + "天");
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        stats.put("totalRecords", records.size());

        if (!records.isEmpty()) {
            // 平均情绪分
            double avgScore = records.stream()
                    .mapToInt(MoodRecord::getMoodScore)
                    .average()
                    .orElse(0.0);
            stats.put("averageMoodScore", Math.round(avgScore * 100) / 100.0);

            // 最佳/最差心情
            int bestScore = records.stream()
                    .mapToInt(MoodRecord::getMoodScore)
                    .max().orElse(0);
            int worstScore = records.stream()
                    .mapToInt(MoodRecord::getMoodScore)
                    .min().orElse(0);
            stats.put("bestScore", bestScore);
            stats.put("worstScore", worstScore);

            // 情绪分布
            Map<String, Long> distribution = records.stream()
                    .collect(Collectors.groupingBy(MoodRecord::getMoodLabel, Collectors.counting()));
            stats.put("moodDistribution", distribution);

            // 高频触发事件
            Map<String, Long> triggerCounts = records.stream()
                    .filter(r -> r.getTriggerEvent() != null && !r.getTriggerEvent().isEmpty())
                    .collect(Collectors.groupingBy(MoodRecord::getTriggerEvent, Collectors.counting()));

            List<Map.Entry<String, Long>> topTriggers = triggerCounts.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .limit(5)
                    .collect(Collectors.toList());
            stats.put("topTriggers", topTriggers);

            // 情绪趋势分析
            Map<LocalDate, Double> dailyAverages = records.stream()
                    .collect(Collectors.groupingBy(
                            MoodRecord::getRecordDate,
                            Collectors.averagingInt(MoodRecord::getMoodScore)
                    ));
            stats.put("dailyTrends", dailyAverages);
        }

        return stats;
    }

    @Override
    @Transactional
    public void syncOfflineRecords(String userId, MoodRecordRequest[] records) {
        for (MoodRecordRequest request : records) {
            request.setUserId(userId);
            request.setIsOffline(false);
            saveMoodRecord(request);
        }
        log.info("用户{}同步了{}条离线情绪记录", userId, records.length);
    }

    private void updateUserEmotionTrend(String userId) {
        // 计算最近30天的平均情绪
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(29);

        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .between("record_date", startDate, endDate);

        List<MoodRecord> recentRecords = moodRecordMapper.selectList(query);

        if (!recentRecords.isEmpty()) {
            double avgScore = recentRecords.stream()
                    .mapToInt(MoodRecord::getMoodScore)
                    .average()
                    .orElse(0.0);

            UserInfo user = userInfoMapper.selectById(userId);
            if (user != null) {
                // 将 double 转换为 BigDecimal，保留2位小数
                BigDecimal avgScoreBigDecimal = BigDecimal.valueOf(avgScore)
                        .setScale(2, RoundingMode.HALF_UP);
                user.setEmotionScoreAvg(avgScoreBigDecimal);

                // 更新当前情绪状态（基于最近3天的记录）
                LocalDate recentStart = endDate.minusDays(2);
                List<MoodRecord> recent3Days = recentRecords.stream()
                        .filter(r -> !r.getRecordDate().isBefore(recentStart))
                        .collect(Collectors.toList());

                if (!recent3Days.isEmpty()) {
                    int latestScore = recent3Days.get(recent3Days.size() - 1).getMoodScore();
                    String currentMood = mapScoreToMoodLabel(latestScore);
                    user.setCurrentMood(currentMood);
                }

                userInfoMapper.updateById(user);
            }
        }
    }

    private String mapScoreToMoodLabel(int score) {
        if (score <= 2) return "low";
        if (score == 3) return "neutral";
        if (score == 4) return "good";
        return "excellent";
    }
}