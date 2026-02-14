package com.ityang.hdcode.dao.dao;

import com.ityang.hdcode.dao.entity.EmergencyFlow;
import com.ityang.hdcode.dao.mapper.EmergencyFlowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class EmergencyFlowDao {

    @Autowired
    private EmergencyFlowMapper emergencyFlowMapper;

    public EmergencyFlow getActiveBySessionId(String sessionId) {
        return emergencyFlowMapper.selectActiveBySessionId(sessionId);
    }

    public List<EmergencyFlow> getRecentCompletedByUser(String userId, int limit) {
        return emergencyFlowMapper.selectRecentCompletedByUser(userId, limit);
    }

    public int getCompletedCountSince(String userId, LocalDateTime startTime) {
        return emergencyFlowMapper.countCompletedEmergenciesSince(userId, startTime);
    }

    public void updateCompletionTime(Long flowId, LocalDateTime endTime) {
        emergencyFlowMapper.updateCompletionTime(flowId, endTime);
    }
}
