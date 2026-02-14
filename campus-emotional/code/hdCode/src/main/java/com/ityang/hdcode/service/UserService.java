package com.ityang.hdcode.service;

public interface UserService {
    /**
     * 用户注册/登录
     */
    Object registerOrLogin(String deviceId);

    /**
     * 获取用户画像
     */
    Object getUserProfile(String userId);

    /**
     * 更新用户信息
     */
    void updateUserProfile(String userId, String nickname, String avatarUrl);

    /**
     * 获取用户统计数据
     */
    Object getUserStatistics(String userId);

    /**
     * 用户登出
     */
    void logout(String userId);
}