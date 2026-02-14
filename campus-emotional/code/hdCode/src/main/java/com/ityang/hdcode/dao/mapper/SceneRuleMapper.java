package com.ityang.hdcode.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.SceneRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SceneRuleMapper extends BaseMapper<SceneRule> {

    @Select("SELECT * FROM scene_rule WHERE is_active = 1 ORDER BY priority DESC")
    List<SceneRule> selectActiveRules();

    @Select("SELECT * FROM scene_rule WHERE scene_code = #{sceneCode}")
    SceneRule selectBySceneCode(@Param("sceneCode") String sceneCode);

    @Select("SELECT DISTINCT scene_code, scene_name FROM scene_rule WHERE is_active = 1")
    List<SceneRule> selectAllSceneCodes();

    @Select("SELECT * FROM scene_rule WHERE keywords LIKE CONCAT('%', #{keyword}, '%') " +
            "AND is_active = 1 ORDER BY priority DESC")
    List<SceneRule> selectByKeyword(@Param("keyword") String keyword);

    @Select("SELECT scene_code, COUNT(*) as usage_count " +
            "FROM dialogue_record WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY scene_code ORDER BY usage_count DESC")
    List<SceneRule> selectSceneUsageStatistics();
}
