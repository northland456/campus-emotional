package com.ityang.hdcode.service;

public interface ExerciseService {
    /**
     * 获取每日推荐练习
     */
    Object getDailyExercise(String userId);

    /**
     * 根据情绪推荐练习
     */
    Object recommendExercises(String userId, String emotion);

    /**
     * 按类型获取练习
     */
    Object getExercisesByType(String type, int page, int size);

    /**
     * 标记练习完成
     */
    void completeExercise(String userId, Long exerciseId);

    /**
     * 获取练习完成历史
     */
    Object getExerciseHistory(String userId, int page, int size);
}