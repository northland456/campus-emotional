package com.ityang.hdcode.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.EmergencyFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface EmergencyFlowMapper extends BaseMapper<EmergencyFlow> {

    @Select("SELECT * FROM emergency_flow WHERE user_id = #{userId} AND is_completed = 1 " +
            "ORDER BY end_time DESC LIMIT #{limit}")
    List<EmergencyFlow> selectRecentCompletedByUser(@Param("userId") String userId,
                                                    @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM emergency_flow WHERE user_id = #{userId} " +
            "AND start_time >= #{startTime} AND is_completed = 1")
    Integer countCompletedEmergenciesSince(@Param("userId") String userId,
                                           @Param("startTime") LocalDateTime startTime);

    @Select("SELECT * FROM emergency_flow WHERE session_id = #{sessionId} AND is_completed = 0")
    EmergencyFlow selectActiveBySessionId(@Param("sessionId") String sessionId);

    @Select("SELECT DATE(start_time) as date, COUNT(*) as count " +
            "FROM emergency_flow WHERE user_id = #{userId} AND is_completed = 1 " +
            "GROUP BY DATE(start_time) ORDER BY date DESC LIMIT #{days}")
    List<EmergencyFlow> selectDailyEmergencyStats(@Param("userId") String userId,
                                                  @Param("days") int days);

    @Update("UPDATE emergency_flow SET end_time = #{endTime} WHERE flow_id = #{flowId}")
    int updateCompletionTime(@Param("flowId") Long flowId,
                             @Param("endTime") LocalDateTime endTime);
}