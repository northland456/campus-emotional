package com.ityang.hdcode.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.MoodRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface MoodRecordMapper extends BaseMapper<MoodRecord> {

    @Select("SELECT * FROM mood_record WHERE user_id = #{userId} " +
            "AND record_date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY record_date ASC")
    List<MoodRecord> selectByDateRange(@Param("userId") String userId,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    @Select("SELECT mood_label, COUNT(*) as count FROM mood_record " +
            "WHERE user_id = #{userId} AND record_date >= #{startDate} " +
            "GROUP BY mood_label ORDER BY count DESC")
    List<Map<String, Object>> selectMoodDistribution(@Param("userId") String userId,
                                                     @Param("startDate") LocalDate startDate);

    @Select("SELECT record_date, AVG(mood_score) as avg_score FROM mood_record " +
            "WHERE user_id = #{userId} AND record_date >= #{startDate} " +
            "GROUP BY record_date ORDER BY record_date ASC")
    List<Map<String, Object>> selectDailyAverageScores(@Param("userId") String userId,
                                                       @Param("startDate") LocalDate startDate);

    @Select("SELECT * FROM mood_record WHERE user_id = #{userId} " +
            "AND record_date = #{date}")
    MoodRecord selectByUserAndDate(@Param("userId") String userId,
                                   @Param("date") LocalDate date);

    @Select("SELECT COUNT(DISTINCT record_date) as streak_days FROM (" +
            "SELECT record_date FROM mood_record " +
            "WHERE user_id = #{userId} AND record_date <= CURDATE() " +
            "ORDER BY record_date DESC) as dates " +
            "WHERE record_date = CURDATE() - INTERVAL (ROW_NUMBER() OVER (ORDER BY record_date DESC) - 1) DAY")
    Integer selectCurrentStreakDays(@Param("userId") String userId);

    @Select("SELECT trigger_event, COUNT(*) as count FROM mood_record " +
            "WHERE user_id = #{userId} AND trigger_event IS NOT NULL " +
            "AND record_date >= #{startDate} GROUP BY trigger_event " +
            "ORDER BY count DESC LIMIT #{limit}")
    List<Map<String, Object>> selectTopTriggers(@Param("userId") String userId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("limit") int limit);
}