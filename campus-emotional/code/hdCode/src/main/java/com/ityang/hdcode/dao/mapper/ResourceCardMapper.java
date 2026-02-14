package com.ityang.hdcode.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ityang.hdcode.dao.entity.ResourceCard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ResourceCardMapper extends BaseMapper<ResourceCard> {

    @Select("SELECT * FROM resource_card WHERE resource_type = #{type} " +
            "AND is_available = 1 ORDER BY is_hot DESC, view_count DESC " +
            "LIMIT #{limit}")
    List<ResourceCard> selectByTypeWithLimit(@Param("type") String type,
                                             @Param("limit") int limit);

    @Select("SELECT * FROM resource_card WHERE is_hot = 1 AND is_available = 1 " +
            "ORDER BY RAND() LIMIT #{count}")
    List<ResourceCard> selectRandomHotResources(@Param("count") int count);

    @Select("SELECT * FROM resource_card WHERE " +
            "location_lat IS NOT NULL AND location_lng IS NOT NULL " +
            "AND SQRT(POW((location_lat - #{lat}) * 111319, 2) + " +
            "POW((location_lng - #{lng}) * 111319 * COS(RADIANS(#{lat})), 2)) <= #{radius} " +
            "AND is_available = 1 ORDER BY distance ASC")
    List<ResourceCard> selectNearbyByDistance(@Param("lat") BigDecimal lat,
                                              @Param("lng") BigDecimal lng,
                                              @Param("radius") int radius);

    @Select("SELECT DISTINCT resource_type FROM resource_card WHERE is_available = 1")
    List<String> selectAvailableResourceTypes();

    @Update("UPDATE resource_card SET view_count = view_count + 1 WHERE card_id = #{cardId}")
    int incrementViewCount(@Param("cardId") Long cardId);

    @Select("SELECT * FROM resource_card WHERE tags LIKE CONCAT('%', #{tag}, '%') " +
            "AND is_available = 1 ORDER BY is_hot DESC, view_count DESC")
    List<ResourceCard> selectByTag(@Param("tag") String tag);

    @Select("SELECT * FROM resource_card WHERE " +
            "MATCH(title, description, subtitle) AGAINST(#{keyword} IN NATURAL LANGUAGE MODE) " +
            "AND is_available = 1 ORDER BY is_hot DESC, view_count DESC")
    List<ResourceCard> fullTextSearch(@Param("keyword") String keyword);
}