package com.ityang.hdcode.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.util.Map;

@Data
public class PushNotificationRequest {
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotBlank(message = "推送类型不能为空")
    private String type; // daily_exercise/emergency_reminder/mood_check/resource_recommend

    private String title;
    private String content;
    private Map<String, Object> data; // 额外数据
    private String scheduleTime;       // 计划发送时间
    private Integer priority = 1;      // 优先级 1-5
}