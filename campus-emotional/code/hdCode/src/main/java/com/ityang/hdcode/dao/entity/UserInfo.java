package com.ityang.hdcode.dao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_info")
public class UserInfo {
    @TableId(type = IdType.INPUT)
    private String userId;

    private String deviceId;
    private String nickname;
    private String avatarUrl;

    private LocalDateTime registerTime;
    private LocalDateTime lastLogin;
    private LocalDateTime lastEmergencyTime;

    private BigDecimal emotionScoreAvg; // 平均情绪分
    private String currentMood; // 当前情绪状态
    private Integer stressLevel; // 压力等级0-10

    private Integer status; // 1-正常，0-禁用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}