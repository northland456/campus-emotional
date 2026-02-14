package com.ityang.hdcode.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class DialogueRequest {
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    private String sessionId;

    @NotBlank(message = "输入内容不能为空")
    private String content;

    private String inputType = "text"; // text/voice
    private String location;           // 位置信息
    private String deviceInfo;         // 设备信息
    private String emotionContext;     // 情绪上下文
    private String previousContext;    // 之前的对话上下文
}
