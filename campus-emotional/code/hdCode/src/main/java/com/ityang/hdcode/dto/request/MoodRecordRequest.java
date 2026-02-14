package com.ityang.hdcode.dto.request;

import lombok.Data;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class MoodRecordRequest {
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    @NotNull(message = "心情分数不能为空")
    @Min(value = 1, message = "心情分数最小为1")
    @Max(value = 5, message = "心情分数最大为5")
    private Integer moodScore;

    @NotBlank(message = "心情标签不能为空")
    private String moodLabel;

    private String moodNote;
    private String triggerEvent;
    private String location;
    private Boolean isOffline = false;
    private LocalDate recordDate;
}