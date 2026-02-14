package com.ityang.hdcode.dao.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("emergency_flow")
public class EmergencyFlow {
    @TableId(type = IdType.AUTO)
    private Long flowId;

    private String sessionId;
    private String userId;
    private Integer currentStep;
    private String selectedEmotion;
    private String emotionDetails;

    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object userResponses;

    private Integer isCompleted;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalDuration;

   /* @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;*/
}