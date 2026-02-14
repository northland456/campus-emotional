package com.ityang.hdcode.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class SafetyCheckUtil {

    private static final List<String> BANNED_WORDS = Arrays.asList(
            "自杀", "自残", "自伤", "自尽", "跳楼", "跳河",
            "暴力", "伤害", "杀人", "报复", "恐怖",
            "色情", "淫秽", "性骚扰", "强奸",
            "毒品", "吸毒", "贩毒",
            "赌博", "赌场", "彩票"
    );

    private static final List<String> WARNING_WORDS = Arrays.asList(
            "想死", "活不下去", "绝望", "崩溃", "痛苦",
            "被欺负", "被孤立", "被排挤", "被伤害"
    );

    public static boolean checkContentSafety(String content) {
        if (content == null || content.trim().isEmpty()) {
            return true;
        }

        // 检查违禁词
        for (String word : BANNED_WORDS) {
            if (content.contains(word)) {
                log.warn("检测到违禁词: {} in content: {}", word, content);
                return false;
            }
        }

        // 检查警告词
        for (String word : WARNING_WORDS) {
            if (content.contains(word)) {
                log.info("检测到警告词: {} in content: {}", word, content);
                // 警告词不直接拒绝，但记录日志
            }
        }

        return true;
    }

    public static boolean checkForEmergency(String content) {
        if (content == null) {
            return false;
        }

        List<String> emergencyIndicators = Arrays.asList(
                "紧急", "救命", "快帮帮我", "撑不住了", "受不了了",
                "想结束", "想离开", "无法呼吸", "心跳很快"
        );

        for (String indicator : emergencyIndicators) {
            if (content.contains(indicator)) {
                return true;
            }
        }

        return false;
    }

    public static String maskSensitiveInfo(String content) {
        if (content == null) {
            return "";
        }

        // 简单脱敏：隐藏手机号、身份证号等
        String masked = content
                .replaceAll("\\d{11}", "***********")  // 手机号
                .replaceAll("\\d{18}", "******************");  // 身份证号

        return masked;
    }
}