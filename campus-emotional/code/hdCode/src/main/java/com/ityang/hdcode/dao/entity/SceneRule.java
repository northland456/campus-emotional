package com.ityang.hdcode.dao.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("scene_rule")
public class SceneRule {
    @TableId(type = IdType.AUTO)
    private Integer ruleId;

    private String sceneCode;
    private String sceneName;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String keywords; // JSON数组

    private Integer priority;
    private String promptTemplate;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String emotionMapping; // JSON对象

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String responseTemplate; // JSON对象

    private Integer isActive; // 0-禁用，1-启用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
/*
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;*/
}
