package com.ityang.hdcode.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class EmergencyRequest {
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    private String sessionId;
    private Integer step;
    private String selectedEmotion;
    private String userInput;
    private String location;
    private String deviceInfo;
}
