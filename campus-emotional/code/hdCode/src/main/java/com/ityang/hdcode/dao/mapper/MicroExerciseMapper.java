package com.ityang.hdcode.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.MicroExercise;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MicroExerciseMapper extends BaseMapper<MicroExercise> {

    @Select("SELECT * FROM micro_exercise WHERE exercise_type = #{type} " +
            "AND difficulty_level <= #{maxDifficulty} " +
            "ORDER BY RAND() LIMIT #{count}")
    List<MicroExercise> selectRandomByTypeAndDifficulty(@Param("type") String type,
                                                        @Param("maxDifficulty") int maxDifficulty,
                                                        @Param("count") int count);

    @Select("SELECT * FROM micro_exercise WHERE is_recommended = 1 " +
            "ORDER BY completed_count DESC, like_count DESC LIMIT #{count}")
    List<MicroExercise> selectTopRecommended(@Param("count") int count);

    @Select("SELECT exercise_type, COUNT(*) as count, " +
            "AVG(completed_count) as avg_completions FROM micro_exercise " +
            "GROUP BY exercise_type ORDER BY count DESC")
    List<MicroExercise> selectTypeStatistics();

    @Update("UPDATE micro_exercise SET completed_count = completed_count + 1 " +
            "WHERE exercise_id = #{exerciseId}")
    int incrementCompletedCount(@Param("exerciseId") Long exerciseId);

    @Update("UPDATE micro_exercise SET like_count = like_count + 1 " +
            "WHERE exercise_id = #{exerciseId}")
    int incrementLikeCount(@Param("exerciseId") Long exerciseId);

    @Select("SELECT * FROM micro_exercise WHERE suitable_moods LIKE CONCAT('%', #{mood}, '%') " +
            "AND difficulty_level <= #{maxDifficulty} " +
            "ORDER BY RAND() LIMIT #{count}")
    List<MicroExercise> selectByMoodAndDifficulty(@Param("mood") String mood,
                                                  @Param("maxDifficulty") int maxDifficulty,
                                                  @Param("count") int count);

    @Select("SELECT * FROM micro_exercise WHERE estimated_minutes <= #{maxMinutes} " +
            "ORDER BY completed_count DESC LIMIT #{count}")
    List<MicroExercise> selectQuickExercises(@Param("maxMinutes") int maxMinutes,
                                             @Param("count") int count);
}
