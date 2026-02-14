package com.ityang.hdcode.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dialogue_record")
public class DialogueRecord {
    @TableId(type = IdType.AUTO)
    private Long recordId;

    private String sessionId;
    private String userId;
    private String dialogueType; // emergency/resource/daily
    private String inputContent;
    private String aiResponse;
    private String sceneType;
    private Integer emotionScore; // 1-10分
    private Integer responseTimeMs;
    private Integer isSafetyPassed; // 0-未通过，1-通过

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
/*
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;*/
}
