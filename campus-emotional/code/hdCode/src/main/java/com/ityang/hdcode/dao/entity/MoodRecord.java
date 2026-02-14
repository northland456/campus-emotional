package com.ityang.hdcode.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("mood_record")
public class MoodRecord {
    @TableId(type = IdType.AUTO)
    private Long recordId;

    private String userId;
    private LocalDate recordDate;
    private LocalDateTime recordTime;
    private Integer moodScore;
    private String moodLabel;
    private String moodNote;
    private String triggerEvent;
    private String location;
    private Integer isOffline;
    private Integer isSynced;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
/*
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;*/
}