package com.ityang.hdcode.dto.request;


import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ExerciseCompleteRequest {
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotNull(message = "练习ID不能为空")
    private Long exerciseId;

    private Integer actualMinutes; // 实际用时（分钟）
    private String feedback;       // 用户反馈
    private Integer rating;        // 评分 1-5
    private Boolean isHelpful;     // 是否有帮助
}