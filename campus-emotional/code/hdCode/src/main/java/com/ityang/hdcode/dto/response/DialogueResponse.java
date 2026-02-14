package com.ityang.hdcode.dto.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DialogueResponse {
    private String responseId;
    private String sessionId;
    private String scene;          // 识别出的场景
    private Double confidence;     // 置信度
    private String replyText;      // AI回复文本
    private String replyType;      // text_only/guided_choice/resource_cards

    // 引导选择项
    private List<ChoiceOption> choices;

    // 行动建议
    private List<ActionItem> actions;

    // 资源提示
    private String resourceHint;

    // 情绪分析
    private EmotionAnalysis emotionAnalysis;

    // 处理信息
    private Long processingTime;
    private Boolean isSafetyPassed;
    private String safetyLevel;    // safe/warning/danger

    // 下一步建议
    private String nextStepSuggestion;

    // 上下文信息
    private Map<String, Object> context;

    @Data
    public static class ChoiceOption {
        private String text;
        private String value;
        private String type;       // emotion/action/resource
        private String icon;
        private Boolean isDefault;
    }

    @Data
    public static class ActionItem {
        private String type;       // micro_action/resource/exercise
        private String title;
        private String description;
        private String timeRequired; // 如"5分钟"
        private String url;
        private String icon;
        private Integer priority;   // 优先级 1-10
    }

    @Data
    public static class EmotionAnalysis {
        private String detectedEmotion;
        private Integer confidenceScore; // 0-100
        private List<String> keywords;
        private String intensity;        // low/medium/high
        private String sentiment;        // positive/neutral/negative
        private List<EmotionChange> changes; // 情绪变化趋势
    }

    @Data
    public static class EmotionChange {
        private String from;
        private String to;
        private String reason;
        private Double probability;
    }
}