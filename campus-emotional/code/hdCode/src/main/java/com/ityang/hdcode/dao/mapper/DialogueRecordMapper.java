package com.ityang.hdcode.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.DialogueRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface DialogueRecordMapper extends BaseMapper<DialogueRecord> {

    @Select("SELECT * FROM dialogue_record WHERE user_id = #{userId} " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<DialogueRecord> selectRecentByUser(@Param("userId") String userId,
                                            @Param("limit") int limit);

    @Select("SELECT scene_type, COUNT(*) as count FROM dialogue_record " +
            "WHERE create_time >= #{startTime} GROUP BY scene_type " +
            "ORDER BY count DESC")
    List<Map<String, Object>> selectSceneStatistics(@Param("startTime") LocalDateTime startTime);

    @Select("SELECT DATE(create_time) as date, COUNT(*) as count, " +
            "AVG(response_time_ms) as avg_response_time " +
            "FROM dialogue_record WHERE create_time >= #{startTime} " +
            "GROUP BY DATE(create_time) ORDER BY date DESC")
    List<Map<String, Object>> selectDailyDialogueStats(@Param("startTime") LocalDateTime startTime);

    @Select("SELECT COUNT(DISTINCT user_id) as active_users, " +
            "COUNT(*) as total_dialogues, AVG(response_time_ms) as avg_response_time " +
            "FROM dialogue_record WHERE create_time >= #{startTime}")
    Map<String, Object> selectOverviewStats(@Param("startTime") LocalDateTime startTime);

    @Select("SELECT user_id, COUNT(*) as dialogue_count, " +
            "AVG(emotion_score) as avg_emotion_score " +
            "FROM dialogue_record WHERE create_time >= #{startTime} " +
            "GROUP BY user_id ORDER BY dialogue_count DESC LIMIT #{limit}")
    List<Map<String, Object>> selectTopActiveUsers(@Param("startTime") LocalDateTime startTime,
                                                   @Param("limit") int limit);

    @Select("SELECT * FROM dialogue_record WHERE is_safety_passed = 0 " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<DialogueRecord> selectSafetyViolations(@Param("limit") int limit);
}