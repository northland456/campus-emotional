package com.ityang.hdcode.service;

import com.ityang.hdcode.dto.request.EmergencyRequest;
import com.ityang.hdcode.dto.response.EmergencyResponse;

public interface EmergencyService {
    /**
     * 开始5分钟情绪急救
     */
    EmergencyResponse startEmergency(String userId);

    /**
     * 处理急救流程的下一步
     */
    EmergencyResponse processEmergencyStep(EmergencyRequest request);

    /**
     * 获取急救流程状态
     */
    EmergencyResponse getEmergencyStatus(String sessionId);

    /**
     * 取消急救流程
     */
    void cancelEmergency(String sessionId);

    /**
     * 获取用户的急救历史
     */
    Object getEmergencyHistory(String userId, int page, int size);
}