package com.ityang.hdcode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ityang.hdcode.dao.entity.EmergencyFlow;
import com.ityang.hdcode.dao.entity.MoodRecord;
import com.ityang.hdcode.dao.entity.UserInfo;
import com.ityang.hdcode.dao.mapper.EmergencyFlowMapper;
import com.ityang.hdcode.dao.mapper.MoodRecordMapper;
import com.ityang.hdcode.dao.mapper.UserInfoMapper;
import com.ityang.hdcode.service.UserService;
import com.ityang.hdcode.utils.DeviceIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired
    private MoodRecordMapper moodRecordMapper;

    @Autowired
    private EmergencyFlowMapper emergencyFlowMapper;

    @Override
    @Transactional
    public Object registerOrLogin(String deviceId) {
        if (deviceId == null || deviceId.trim().isEmpty()) {
            deviceId = DeviceIdUtil.generateDeviceId();
        }

        // 查找现有用户
        QueryWrapper<UserInfo> query = new QueryWrapper<>();
        query.eq("device_id", deviceId);
        UserInfo existingUser = userInfoMapper.selectOne(query);

        if (existingUser != null) {
            // 更新最后登录时间
            existingUser.setLastLogin(LocalDateTime.now());
            userInfoMapper.updateById(existingUser);

            log.info("用户登录: userId={}, nickname={}",
                    existingUser.getUserId(), existingUser.getNickname());
            return buildUserResponse(existingUser);
        }

        // 创建新用户
        UserInfo newUser = new UserInfo();
        String userId = "user_" + System.currentTimeMillis() + "_" +
                UUID.randomUUID().toString().substring(0, 6);

        newUser.setUserId(userId);
        newUser.setDeviceId(deviceId);
        newUser.setNickname(generateRandomNickname());
        newUser.setRegisterTime(LocalDateTime.now());
        newUser.setLastLogin(LocalDateTime.now());

        // 将 double 转换为 BigDecimal
        newUser.setEmotionScoreAvg(new BigDecimal("0.0")); // 使用字符串构造避免精度问题

        newUser.setCurrentMood("neutral");
        newUser.setStatus(1);

        userInfoMapper.insert(newUser);

        log.info("新用户注册: userId={}, deviceId={}, nickname={}",
                userId, deviceId, newUser.getNickname());

        return buildUserResponse(newUser);
    }

    private String generateRandomNickname() {
        String[] adjectives = {"阳光", "快乐", "智慧", "勇敢", "温柔", "开朗", "独特", "幸运"};
        String[] nouns = {"小情绪", "小伙伴", "小天使", "小星星", "小太阳", "小彩虹", "小云朵"};

        String adj = adjectives[(int) (Math.random() * adjectives.length)];
        String noun = nouns[(int) (Math.random() * nouns.length)];

        return adj + noun;
    }

    private Map<String, Object> buildUserResponse(UserInfo user) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", user.getUserId());
        response.put("nickname", user.getNickname());
        response.put("avatarUrl", user.getAvatarUrl());
        response.put("registerTime", user.getRegisterTime());
        response.put("emotionScoreAvg", user.getEmotionScoreAvg());
        response.put("currentMood", user.getCurrentMood());
        response.put("lastLogin", user.getLastLogin());
        return response;
    }

    @Override
    public Object getUserProfile(String userId) {
        UserInfo user = userInfoMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + userId);
        }

        Map<String, Object> profile = new HashMap<>();
        profile.put("basicInfo", buildUserResponse(user));

        // 添加统计信息
        Map<String, Object> stats = getUserStatisticsInternal(userId);
        profile.put("statistics", stats);

        // 添加最近活动
        Map<String, Object> recentActivities = getRecentActivities(userId);
        profile.put("recentActivities", recentActivities);

        return profile;
    }

    private Map<String, Object> getUserStatisticsInternal(String userId) {
        Map<String, Object> stats = new HashMap<>();

        // 情绪记录统计
        QueryWrapper<MoodRecord> moodQuery = new QueryWrapper<>();
        moodQuery.eq("user_id", userId);
        long totalMoodRecords = moodRecordMapper.selectCount(moodQuery);
        stats.put("totalMoodRecords", totalMoodRecords);

        // 最近30天记录
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        moodQuery.ge("record_date", thirtyDaysAgo);
        long recentMoodRecords = moodRecordMapper.selectCount(moodQuery);
        stats.put("recentMoodRecords", recentMoodRecords);

        // 急救记录统计
        QueryWrapper<EmergencyFlow> emergencyQuery = new QueryWrapper<>();
        emergencyQuery.eq("user_id", userId)
                .eq("is_completed", 1);
        long totalEmergencies = emergencyFlowMapper.selectCount(emergencyQuery);
        stats.put("totalEmergencies", totalEmergencies);

        // 最近30天急救
        emergencyQuery.ge("end_time", thirtyDaysAgo.atStartOfDay());
        long recentEmergencies = emergencyFlowMapper.selectCount(emergencyQuery);
        stats.put("recentEmergencies", recentEmergencies);

        // 连续记录天数
        long streakDays = calculateStreakDays(userId);
        stats.put("streakDays", streakDays);

        return stats;
    }

    private long calculateStreakDays(String userId) {
        // 简单实现：检查最近连续记录的天数
        QueryWrapper<MoodRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .orderByDesc("record_date")
                .last("LIMIT 30");

        List<MoodRecord> recentRecords = moodRecordMapper.selectList(query);

        long streak = 0;
        LocalDate currentDate = LocalDate.now();

        for (MoodRecord record : recentRecords) {
            if (record.getRecordDate().equals(currentDate) ||
                    record.getRecordDate().equals(currentDate.minusDays(streak))) {
                streak++;
            } else {
                break;
            }
        }

        return streak;
    }

    private Map<String, Object> getRecentActivities(String userId) {
        Map<String, Object> activities = new HashMap<>();

        // 最近情绪记录
        QueryWrapper<MoodRecord> moodQuery = new QueryWrapper<>();
        moodQuery.eq("user_id", userId)
                .orderByDesc("record_date", "record_time")
                .last("LIMIT 5");
        List<MoodRecord> recentMoods = moodRecordMapper.selectList(moodQuery);
        activities.put("recentMoods", recentMoods);

        // 最近急救记录
        QueryWrapper<EmergencyFlow> emergencyQuery = new QueryWrapper<>();
        emergencyQuery.eq("user_id", userId)
                .eq("is_completed", 1)
                .orderByDesc("end_time")
                .last("LIMIT 3");
        List<EmergencyFlow> recentEmergencies = emergencyFlowMapper.selectList(emergencyQuery);
        activities.put("recentEmergencies", recentEmergencies);

        return activities;
    }

    @Override
    @Transactional
    public void updateUserProfile(String userId, String nickname, String avatarUrl) {
        UserInfo user = userInfoMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + userId);
        }

        boolean updated = false;

        if (nickname != null && !nickname.trim().isEmpty()) {
            user.setNickname(nickname.trim());
            updated = true;
        }

        if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
            user.setAvatarUrl(avatarUrl.trim());
            updated = true;
        }

        if (updated) {
            user.setUpdateTime(LocalDateTime.now());
            userInfoMapper.updateById(user);
            log.info("用户资料更新: userId={}, nickname={}", userId, nickname);
        }
    }

    @Override
    public Object getUserStatistics(String userId) {
        return getUserStatisticsInternal(userId);
    }

    @Override
    @Transactional
    public void logout(String userId) {
        UserInfo user = userInfoMapper.selectById(userId);
        if (user != null) {
            // 这里可以记录登出日志或进行其他清理操作
            log.info("用户登出: userId={}", userId);

            // 更新最后活动时间（如果需要）
            user.setUpdateTime(LocalDateTime.now());
            userInfoMapper.updateById(user);
        }
    }
}