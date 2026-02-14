package com.ityang.hdcode.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {

    @Select("SELECT * FROM user_info WHERE device_id = #{deviceId}")
    UserInfo selectByDeviceId(@Param("deviceId") String deviceId);

    @Select("SELECT COUNT(*) FROM user_info WHERE register_time >= #{startTime}")
    Integer countNewUsersSince(@Param("startTime") LocalDateTime startTime);

    @Select("SELECT DATE(register_time) as date, COUNT(*) as count " +
            "FROM user_info WHERE register_time >= #{startTime} " +
            "GROUP BY DATE(register_time) ORDER BY date DESC")
    List<Map<String, Object>> selectDailyRegistrationStats(@Param("startTime") LocalDateTime startTime);

    @Select("SELECT user_id, nickname, emotion_score_avg, last_login " +
            "FROM user_info WHERE status = 1 " +
            "ORDER BY last_login DESC LIMIT #{limit}")
    List<Map<String, Object>> selectRecentActiveUsers(@Param("limit") int limit);

    @Update("UPDATE user_info SET last_login = #{loginTime} WHERE user_id = #{userId}")
    int updateLastLogin(@Param("userId") String userId,
                        @Param("loginTime") LocalDateTime loginTime);

    @Update("UPDATE user_info SET emotion_score_avg = #{score}, current_mood = #{mood}, " +
            "update_time = NOW() WHERE user_id = #{userId}")
    int updateEmotionStatus(@Param("userId") String userId,
                            @Param("score") Double score,
                            @Param("mood") String mood);

    @Select("SELECT AVG(emotion_score_avg) as avg_score, " +
            "COUNT(*) as user_count FROM user_info WHERE status = 1")
    Map<String, Object> selectOverallEmotionStats();

    @Select("SELECT user_id, nickname, TIMESTAMPDIFF(DAY, last_login, NOW()) as days_inactive " +
            "FROM user_info WHERE status = 1 AND last_login < #{thresholdDate} " +
            "ORDER BY last_login ASC")
    List<Map<String, Object>> selectInactiveUsers(@Param("thresholdDate") LocalDateTime thresholdDate);
}