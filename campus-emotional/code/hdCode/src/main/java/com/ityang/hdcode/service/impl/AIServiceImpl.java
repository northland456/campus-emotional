package com.ityang.hdcode.service.impl;


import com.ityang.hdcode.service.AIService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
@Slf4j
public class AIServiceImpl implements AIService {

    @Value("${ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${ai.api-key:demo_key}")
    private String apiKey;

    @Value("${ai.endpoint:https://api.example.com/v1/chat/completions}")
    private String endpoint;

    @Value("${ai.max-tokens:500}")
    private int maxTokens;

    private final RestTemplate restTemplate = new RestTemplate();

    // 本地缓存，避免重复调用
    private Map<String, String> sceneCache = new HashMap<>();

    @Override
    public String generateResponse(String prompt, String userInput) {
        if (!aiEnabled) {
            return getFallbackResponse(userInput);
        }

        try {
            // 构建请求
            Map<String, Object> requestBody = new HashMap<>();

            List<Map<String, String>> messages = new ArrayList<>();

            // 创建 system message
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", prompt);
            messages.add(systemMsg);

            // 创建 user message
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userInput);
            messages.add(userMsg);


            requestBody.put("messages", messages);
            requestBody.put("max_tokens", maxTokens);
            requestBody.put("temperature", 0.7);
            requestBody.put("stream", false);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            // 发送请求
            ResponseEntity<Map> response = restTemplate.exchange(
                    endpoint, HttpMethod.POST, request, Map.class);

            // 解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    return message.get("content");
                }
            }

            log.warn("AI服务响应异常，使用备选回复");
            return getFallbackResponse(userInput);

        } catch (Exception e) {
            log.error("调用AI服务失败", e);
            return getFallbackResponse(userInput);
        }
    }

    @Override
    public String recognizeScene(String content, String location) {
        // 使用缓存
        String cacheKey = content + "|" + location;
        if (sceneCache.containsKey(cacheKey)) {
            return sceneCache.get(cacheKey);
        }

        // 简化版场景识别
        content = content.toLowerCase();

        if (content.contains("考试") || content.contains("期末") || content.contains("复习") || content.contains("成绩")) {
            sceneCache.put(cacheKey, "exam_stress");
            return "exam_stress";
        }

        if (content.contains("小组") || content.contains("队友") || content.contains("合作") || content.contains("分工")) {
            sceneCache.put(cacheKey, "group_conflict");
            return "group_conflict";
        }

        if (content.contains("工作") || content.contains("简历") || content.contains("面试") || content.contains("招聘")) {
            sceneCache.put(cacheKey, "career_anxiety");
            return "career_anxiety";
        }

        if (content.contains("朋友") || content.contains("室友") || content.contains("吵架") || content.contains("矛盾")) {
            sceneCache.put(cacheKey, "relationship_issue");
            return "relationship_issue";
        }

        if (content.contains("焦虑") || content.contains("压力") || content.contains("紧张")) {
            sceneCache.put(cacheKey, "anxiety");
            return "anxiety";
        }

        if (content.contains("难过") || content.contains("伤心") || content.contains("低落") || content.contains("抑郁")) {
            sceneCache.put(cacheKey, "depression");
            return "depression";
        }

        if (content.contains("生气") || content.contains("愤怒") || content.contains("发火")) {
            sceneCache.put(cacheKey, "anger");
            return "anger";
        }

        if (content.contains("失眠") || content.contains("睡不着") || content.contains("熬夜")) {
            sceneCache.put(cacheKey, "sleep_issue");
            return "sleep_issue";
        }

        if (content.contains("自习") || content.contains("教室") || content.contains("图书馆")) {
            sceneCache.put(cacheKey, "study_query");
            return "study_query";
        }

        sceneCache.put(cacheKey, "general");
        return "general";
    }

    @Override
    public String getPromptByScene(String sceneCode) {
        Map<String, String> prompts = new HashMap<>();

        prompts.put("exam_stress",
                "你是一名大学心理辅导员，用户正面临考试压力。请按照以下框架回应：\n" +
                        "1. 共情理解：承认用户的压力和焦虑\n" +
                        "2. 提供实用的备考建议\n" +
                        "3. 分享减压技巧\n" +
                        "4. 鼓励和支持\n" +
                        "保持回复简洁，避免空洞安慰，给出具体可操作的建议。");

        prompts.put("group_conflict",
                "用户遇到小组合作问题。请帮助：\n" +
                        "1. 分析沟通问题的根源\n" +
                        "2. 提供解决冲突的策略\n" +
                        "3. 建议情绪调节方法\n" +
                        "4. 如果合适，建议寻求导师帮助\n" +
                        "注重实际解决方案，保持中立客观。");

        prompts.put("career_anxiety",
                "用户对求职感到焦虑。请提供：\n" +
                        "1. 职业规划思路\n" +
                        "2. 简历和面试技巧\n" +
                        "3. 压力管理方法\n" +
                        "4. 结合校园资源给出建议\n" +
                        "提供具体、实用的建议。");

        prompts.put("general",
                "你是一名专业的大学心理辅导员，请用温暖、专业的态度回应用户的问题。\n" +
                        "提供实用的建议和情感支持。\n" +
                        "保持回复简洁明了，避免使用专业术语。\n" +
                        "如果用户的问题超出你的能力范围，建议寻求专业帮助。");

        prompts.put("relationship_issue",
                "用户遇到人际关系问题。请帮助：\n" +
                        "1. 理解双方立场\n" +
                        "2. 提供沟通技巧指导\n" +
                        "3. 建议自我调节方法\n" +
                        "4. 保持中立客观\n" +
                        "避免偏袒任何一方。");

        prompts.put("anxiety",
                "用户感到焦虑。请提供：\n" +
                        "1. 安抚和正常化焦虑感受\n" +
                        "2. 简单的放松技巧\n" +
                        "3. 应对焦虑的具体步骤\n" +
                        "4. 鼓励寻求进一步帮助\n" +
                        "使用温和、支持性的语言。");

        return prompts.getOrDefault(sceneCode, prompts.get("general"));
    }

    private String getFallbackResponse(String userInput) {
        List<String> responses = Arrays.asList(
                "我理解你现在可能有些困扰，深呼吸一下，我们可以慢慢聊聊。",
                "听起来你遇到了一些挑战，我能感受到你的情绪，我们可以一起想办法。",
                "谢谢你愿意分享，虽然我现在可能无法给出完美答案，但我会尽力陪伴和支持你。",
                "这种感受确实不容易，给自己一点时间和空间，我们可以一起面对。",
                "我在这里陪着你，无论你感到什么，都是被允许和被理解的。"
        );

        // 根据输入内容选择回复
        userInput = userInput.toLowerCase();

        if (userInput.contains("谢谢") || userInput.contains("感谢")) {
            return "不客气！能帮到你是我的荣幸。记得照顾好自己。";
        }

        if (userInput.contains("不知道") || userInput.contains("怎么办")) {
            return "当我们不知道该怎么办时，可以先停下来深呼吸。有时候把问题写下来，或者和别人聊聊，会有新的视角。";
        }

        if (userInput.contains("孤独") || userInput.contains("孤单")) {
            return "孤独感袭来的时候确实很难受。很多人都会有这样的时刻，你并不孤单。试着做一些让你感到连接的小事，或者联系一个你信任的人。";
        }

        return responses.get(new Random().nextInt(responses.size()));
    }
}