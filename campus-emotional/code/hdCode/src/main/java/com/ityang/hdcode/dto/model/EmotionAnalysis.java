package com.ityang.hdcode.dto.model;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class EmotionAnalysis {
    private String text;
    private LocalDateTime analysisTime;

    // 情绪检测
    private PrimaryEmotion primaryEmotion;
    private List<SecondaryEmotion> secondaryEmotions;
    private Double emotionIntensity; // 0-1

    // 情绪成分分析
    private Map<String, Double> emotionComponents; // 各种情绪的得分

    // 关键词提取
    private List<Keyword> keywords;
    private List<String> topics;

    // 情绪变化
    private EmotionChange changeFromPrevious;
    private String changePattern;

    // 风险评估
    private RiskAssessment riskAssessment;

    // 建议
    private List<InterventionSuggestion> suggestions;

    // 元数据
    private String analysisModel;
    private Double confidenceScore;
    private String language;

    @Data
    public static class PrimaryEmotion {
        private String name;
        private String category; // basic/social/self-conscious
        private Double score;
        private String description;
        private List<String> synonyms;
    }

    @Data
    public static class SecondaryEmotion {
        private String name;
        private Double score;
        private String relationToPrimary; // component/related/opposite
    }

    @Data
    public static class Keyword {
        private String word;
        private String category; // emotion/event/person/place
        private Double relevance;
        private Integer frequency;
    }

    @Data
    public static class EmotionChange {
        private String from;
        private String to;
        private Double magnitude;
        private String trigger;
        private String pattern; // escalation/de-escalation/oscillation
    }

    @Data
    public static class RiskAssessment {
        private String level; // low/medium/high/critical
        private List<String> riskFactors;
        private List<String> protectiveFactors;
        private String recommendation;
        private Boolean requiresImmediateAttention;
    }

    @Data
    public static class InterventionSuggestion {
        private String type; // immediate/short-term/long-term
        private String title;
        private String description;
        private String rationale;
        private Integer priority; // 1-5
        private String expectedOutcome;
    }
}