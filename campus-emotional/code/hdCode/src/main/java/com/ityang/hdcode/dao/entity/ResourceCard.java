package com.ityang.hdcode.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("resource_card")
public class ResourceCard {
    @TableId(type = IdType.AUTO)
    private Long cardId;

    private String resourceType;
    private String title;
    private String subtitle;
    private String description;
    private String locationName;
    private BigDecimal locationLat;
    private BigDecimal locationLng;
    private Integer distance;
    private String openingHours;
    private String contactInfo;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object tags;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object badges;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object actionButtons;

    private Integer isHot;
    private Integer isAvailable;
    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
