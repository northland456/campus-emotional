package com.ityang.hdcode.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("micro_exercise")
public class MicroExercise {
    @TableId(type = IdType.AUTO)
    private Long exerciseId;

    private String exerciseType; // mindfulness/breathing/cognitive
    private String title;
    private String description;
    private String content;
    private Integer estimatedMinutes; // 预计时长(分钟)

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String suitableScenes; // JSON数组

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String suitableMoods; // JSON数组

    private Integer difficultyLevel; // 1-5级
    private Integer likeCount;
    private Integer completedCount;
    private Integer isRecommended; // 0-普通，1-推荐

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
/*
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;*/
}