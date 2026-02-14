package com.ityang.hdcode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ityang.hdcode.dao.entity.MicroExercise;
import com.ityang.hdcode.dao.entity.UserInfo;
import com.ityang.hdcode.dao.mapper.MicroExerciseMapper;
import com.ityang.hdcode.dao.mapper.UserInfoMapper;
import com.ityang.hdcode.service.ExerciseService;
import com.ityang.hdcode.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ExerciseServiceImpl implements ExerciseService {

    @Autowired
    private MicroExerciseMapper exerciseMapper;

    @Autowired
    private UserInfoMapper userInfoMapper;

    // 用户练习完成记录（实际应该存数据库）
    private Map<String, Set<Long>> userCompletedExercises = new HashMap<>();

    @Override
    public Object getDailyExercise(String userId) {
        // 获取用户信息以了解情绪状态
        UserInfo user = userInfoMapper.selectById(userId);
        String userMood = user != null ? user.getCurrentMood() : "neutral";

        // 根据用户情绪推荐练习
        QueryWrapper<MicroExercise> query = new QueryWrapper<>();
        query.eq("is_recommended", 1);

        // 根据情绪筛选适合的练习
        if (userMood != null) {
            switch (userMood.toLowerCase()) {
                case "low":
                case "depression":
                    query.like("suitable_moods", "depression");
                    break;
                case "anxiety":
                case "stress":
                    query.like("suitable_moods", "anxiety");
                    break;
                case "anger":
                    query.like("suitable_moods", "anger");
                    break;
            }
        }

        query.orderByAsc("difficulty_level")
                .last("LIMIT 1");

        MicroExercise dailyExercise = exerciseMapper.selectOne(query);

        if (dailyExercise == null) {
            // 如果没有找到匹配的，返回一个通用的
            query = new QueryWrapper<>();
            query.eq("difficulty_level", 1)
                    .orderByAsc("RAND()")
                    .last("LIMIT 1");
            dailyExercise = exerciseMapper.selectOne(query);
        }

        if (dailyExercise != null) {
            // 增加完成次数
            dailyExercise.setCompletedCount(dailyExercise.getCompletedCount() + 1);
            exerciseMapper.updateById(dailyExercise);
        }

        return buildExerciseResponse(dailyExercise, userId);
    }

    @Override
    public Object recommendExercises(String userId, String emotion) {
        QueryWrapper<MicroExercise> query = new QueryWrapper<>();
        query.eq("is_recommended", 1);

        if (emotion != null && !emotion.isEmpty()) {
            emotion = emotion.toLowerCase();

            // 根据情绪类型推荐
            if (emotion.contains("anxiety") || emotion.contains("stress")) {
                query.like("suitable_moods", "anxiety")
                        .or()
                        .like("suitable_moods", "stress");
            } else if (emotion.contains("depression") || emotion.contains("sad")) {
                query.like("suitable_moods", "depression");
            } else if (emotion.contains("anger") || emotion.contains("mad")) {
                query.like("suitable_moods", "anger");
            } else if (emotion.contains("confusion") || emotion.contains("迷茫")) {
                query.like("suitable_moods", "confusion");
            }
        }

        // 排除已完成的练习
        Set<Long> completed = userCompletedExercises.getOrDefault(userId, new HashSet<>());
        if (!completed.isEmpty()) {
            query.notIn("exercise_id", completed);
        }

        query.orderByAsc("difficulty_level")
                .last("LIMIT 3");

        List<MicroExercise> exercises = exerciseMapper.selectList(query);

        // 如果数量不够，补充一些
        if (exercises.size() < 3) {
            QueryWrapper<MicroExercise> supplementaryQuery = new QueryWrapper<>();
            if (!completed.isEmpty()) {
                supplementaryQuery.notIn("exercise_id", completed);
            }
            supplementaryQuery.orderByAsc("RAND()")
                    .last("LIMIT " + (3 - exercises.size()));
            List<MicroExercise> supplementary = exerciseMapper.selectList(supplementaryQuery);
            exercises.addAll(supplementary);
        }

        // 构建响应
        List<Map<String, Object>> result = exercises.stream()
                .map(exercise -> buildExerciseResponse(exercise, userId))
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("recommendedFor", emotion != null ? emotion : "general");
        response.put("count", result.size());
        response.put("exercises", result);

        return response;
    }

    @Override
    public Object getExercisesByType(String type, int page, int size) {
        QueryWrapper<MicroExercise> query = new QueryWrapper<>();
        query.eq("exercise_type", type)
                .orderByDesc("like_count", "completed_count");

        Page<MicroExercise> result = exerciseMapper.selectPage(new Page<>(page, size), query);

        // 转换响应格式
        Page<Map<String, Object>> responsePage = new Page<>(result.getCurrent(), result.getSize());
        responsePage.setTotal(result.getTotal());
        responsePage.setPages(result.getPages());

        List<Map<String, Object>> records = result.getRecords().stream()
                .map(exercise -> buildExerciseResponse(exercise, null))
                .collect(Collectors.toList());

        responsePage.setRecords(records);

        return responsePage;
    }

    @Override
    @Transactional
    public void completeExercise(String userId, Long exerciseId) {
        // 记录用户完成
        Set<Long> completed = userCompletedExercises.computeIfAbsent(userId, k -> new HashSet<>());
        completed.add(exerciseId);

        // 更新练习完成次数
        MicroExercise exercise = exerciseMapper.selectById(exerciseId);
        if (exercise != null) {
            exercise.setCompletedCount(exercise.getCompletedCount() + 1);
            exerciseMapper.updateById(exercise);

            log.info("用户完成练习: userId={}, exerciseId={}, title={}",
                    userId, exerciseId, exercise.getTitle());
        }

        // 更新用户活动记录（这里可以记录到数据库）
        updateUserActivity(userId, exerciseId);
    }

    private void updateUserActivity(String userId, Long exerciseId) {
        // 这里可以记录用户练习完成历史到数据库
        // 简化版：只更新用户最后活动时间
        UserInfo user = userInfoMapper.selectById(userId);
        if (user != null) {
            user.setUpdateTime(LocalDateTime.now());
            userInfoMapper.updateById(user);
        }
    }

    @Override
    public Object getExerciseHistory(String userId, int page, int size) {
        // 这里应该查询用户练习完成记录表
        // 简化版：返回最近完成的练习ID

        Set<Long> completed = userCompletedExercises.getOrDefault(userId, new HashSet<>());
        List<Long> completedList = new ArrayList<>(completed);

        // 分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, completedList.size());

        if (start >= completedList.size()) {
            return new ArrayList<>();
        }

        List<Long> pageIds = completedList.subList(start, end);

        if (pageIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询练习详情
        QueryWrapper<MicroExercise> query = new QueryWrapper<>();
        query.in("exercise_id", pageIds);
        List<MicroExercise> exercises = exerciseMapper.selectList(query);

        // 按完成时间排序（简化版按ID排序）
        exercises.sort(Comparator.comparing(MicroExercise::getExerciseId).reversed());

        // 构建响应
        List<Map<String, Object>> history = exercises.stream()
                .map(exercise -> {
                    Map<String, Object> record = new HashMap<>();
                    record.put("exerciseId", exercise.getExerciseId());
                    record.put("title", exercise.getTitle());
                    record.put("type", exercise.getExerciseType());
                    record.put("difficulty", exercise.getDifficultyLevel());
                    record.put("estimatedMinutes", exercise.getEstimatedMinutes());
                    record.put("completedTime", LocalDateTime.now().minusDays(
                            (long) (Math.random() * 30))); // 模拟完成时间
                    return record;
                })
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("total", completedList.size());
        response.put("page", page);
        response.put("size", size);
        response.put("totalPages", (int) Math.ceil((double) completedList.size() / size));
        response.put("history", history);

        return response;
    }

    private Map<String, Object> buildExerciseResponse(MicroExercise exercise, String userId) {
        if (exercise == null) {
            return null;
        }

        Map<String, Object> response = new HashMap<>();
        response.put("exerciseId", exercise.getExerciseId());
        response.put("title", exercise.getTitle());
        response.put("type", exercise.getExerciseType());
        response.put("description", exercise.getDescription());
        response.put("content", exercise.getContent());
        response.put("estimatedMinutes", exercise.getEstimatedMinutes());
        response.put("difficultyLevel", exercise.getDifficultyLevel());
        response.put("likeCount", exercise.getLikeCount());
        response.put("completedCount", exercise.getCompletedCount());

        // 解析适用场景和情绪
        if (exercise.getSuitableScenes() != null) {
            try {
                List<String> scenes = JsonUtil.parseList(exercise.getSuitableScenes(), String.class);
                response.put("suitableScenes", scenes);
            } catch (Exception e) {
                response.put("suitableScenes", new ArrayList<>());
            }
        }

        if (exercise.getSuitableMoods() != null) {
            try {
                List<String> moods = JsonUtil.parseList(exercise.getSuitableMoods(), String.class);
                response.put("suitableMoods", moods);
            } catch (Exception e) {
                response.put("suitableMoods", new ArrayList<>());
            }
        }

        // 检查用户是否已完成
        if (userId != null) {
            Set<Long> completed = userCompletedExercises.getOrDefault(userId, new HashSet<>());
            response.put("isCompleted", completed.contains(exercise.getExerciseId()));
        }

        return response;
    }
}
