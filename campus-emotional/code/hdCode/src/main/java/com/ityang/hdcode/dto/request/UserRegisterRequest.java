package com.ityang.hdcode.dto.request;


import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class UserRegisterRequest {
    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    private String nickname;
    private String avatarUrl;
    private String inviteCode; // 邀请码（可选）
}