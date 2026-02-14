package com.ityang.hdcode.dto.response;

import com.ityang.hdcode.dto.model.MicroAction;
import com.ityang.hdcode.dto.model.ResourceLink;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class EmergencyResponse {
    private String sessionId;
    private Integer currentStep;
    private String question;
    private List<EmotionOption> options;
    private String inputHint;
    private EmergencyCard card;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EmotionOption {
        private String label;
        private String value;
        private String icon;
    }

    @Data
    public static class EmergencyCard {
        private String title;
        private String comfortText;
        private List<MicroAction> microActions;
        private List<ResourceLink> resources;
        private String followupAdvice;
        private Integer totalTimeMinutes;
    }
}