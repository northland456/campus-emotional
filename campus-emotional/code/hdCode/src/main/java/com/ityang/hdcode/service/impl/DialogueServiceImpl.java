package com.ityang.hdcode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ityang.hdcode.dao.entity.DialogueRecord;
import com.ityang.hdcode.dao.entity.SceneRule;
import com.ityang.hdcode.dao.mapper.DialogueRecordMapper;
import com.ityang.hdcode.dao.mapper.SceneRuleMapper;
import com.ityang.hdcode.dto.request.DialogueRequest;
import com.ityang.hdcode.dto.response.DialogueResponse;
import com.ityang.hdcode.service.DialogueService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DialogueServiceImpl implements DialogueService {

    @Autowired
    private DialogueRecordMapper dialogueRecordMapper;

    @Autowired
    private SceneRuleMapper sceneRuleMapper;

    @Autowired
    private AIServiceImpl aiService;

    @Autowired
    private ObjectMapper objectMapper;

    // 校园日历数据（可存数据库）
    private static final Map<String, String> CAMPUS_CALENDAR = new HashMap<>();
    static {
        CAMPUS_CALENDAR.put("exam_week_start", "2024-01-10");
        CAMPUS_CALENDAR.put("exam_week_end", "2024-01-20");
        CAMPUS_CALENDAR.put("semester_start", "2024-02-26");
    }

    @Override
    public DialogueResponse processDialogue(DialogueRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            // 1. 安全检查
            if (!checkContentSafety(request.getContent())) {
                return createSafetyWarningResponse();
            }

            // 2. 场景识别
            String scene = recognizeScene(request.getContent(), request.getLocation());
            log.info("对话场景识别: scene={}, input={}", scene, request.getContent());

            // 3. 获取场景Prompt
            String prompt = getPromptByScene(scene);

            // 4. 调用AI生成回复
            String aiResponse = aiService.generateResponse(prompt, request.getContent());

            // 5. 估计情绪分数
            int emotionScore = estimateEmotionScore(request.getContent());

            // 6. 保存对话记录
            saveDialogueRecord(request, scene, aiResponse, emotionScore, startTime);

            // 7. 构建响应
            DialogueResponse response = new DialogueResponse();
            response.setResponseId(generateResponseId());
            response.setSessionId(request.getSessionId() != null ?
                    request.getSessionId() : generateSessionId());
            response.setScene(scene);
            response.setConfidence(0.85);
            response.setReplyText(aiResponse);
            response.setReplyType(getReplyTypeByScene(scene));
            response.setProcessingTime(System.currentTimeMillis() - startTime);
            response.setIsSafetyPassed(true);
            response.setSafetyLevel("safe");

            // 8. 根据场景添加额外信息
            enrichResponseByScene(response, scene, request.getContent());

            return response;

        } catch (Exception e) {
            log.error("处理对话异常", e);
            return createErrorResponse();
        }
    }

    private String recognizeScene(String content, String location) {
        try {
            // 1. 尝试使用AI识别
            String aiScene = aiService.recognizeScene(content, location);
            log.debug("AI场景识别结果: {}", aiScene);

            // 2. 验证AI识别结果是否在规则库中
            if (isValidSceneInRules(aiScene)) {
                return aiScene;
            }

            // 3. 如果AI识别无效，使用规则匹配
            String ruleBasedScene = matchSceneByContentAndLocation(content, location);
            log.debug("规则匹配场景结果: {}", ruleBasedScene);

            return ruleBasedScene;

        } catch (Exception e) {
            log.error("场景识别失败，使用默认场景", e);
            return "general";
        }
    }

    private boolean isValidSceneInRules(String sceneCode) {
        if (sceneCode == null || "general".equals(sceneCode)) {
            return false;
        }

        Long count = sceneRuleMapper.selectCount(
                new QueryWrapper<SceneRule>()
                        .eq("scene_code", sceneCode)
                        .eq("is_active", 1)
        );

        return count != null && count > 0;
    }

    private String matchSceneByContentAndLocation(String content, String location) {
        List<SceneRule> rules = sceneRuleMapper.selectList(new QueryWrapper<SceneRule>()
                .eq("is_active", 1)
                .orderByDesc("priority"));

        String bestMatch = "general";
        int bestScore = 0;

        for (SceneRule rule : rules) {
            int score = calculateMatchScore(rule, content, location);

            if (score > bestScore) {
                bestScore = score;
                bestMatch = rule.getSceneCode();
            }
        }

        return bestMatch;
    }

    private int calculateMatchScore(SceneRule rule, String content, String location) {
        int score = 0;

        // 1. 关键词匹配
        if (rule.getKeywords() != null) {
            try {
                List<String> keywords = objectMapper.readValue(
                        rule.getKeywords(),
                        new TypeReference<List<String>>() {}
                );
                for (String keyword : keywords) {
                    if (content.contains(keyword)) {
                        score += 10;
                    }
                }
            } catch (Exception e) {
                log.error("解析关键词失败: ruleId={}", rule.getRuleId(), e);
            }
        }

        // 2. 优先级加成
        if (rule.getPriority() != null) {
            score += rule.getPriority();
        }

        return score;
    }

    private String getPromptByScene(String sceneCode) {
        SceneRule rule = sceneRuleMapper.selectOne(
                new QueryWrapper<SceneRule>().eq("scene_code", sceneCode));

        if (rule != null && rule.getPromptTemplate() != null) {
            return rule.getPromptTemplate();
        }

        // 使用 AIService 的默认prompt
        return aiService.getPromptByScene(sceneCode);
    }

    private boolean checkContentSafety(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }

        // 敏感词检查
        List<String> bannedWords = Arrays.asList("自杀", "自残", "暴力", "伤害");
        for (String word : bannedWords) {
            if (content.contains(word)) {
                log.warn("检测到敏感内容: {}", content);
                return false;
            }
        }

        return true;
    }

    private int estimateEmotionScore(String content) {
        content = content.toLowerCase();

        Map<Pattern, Integer> emotionPatterns = new HashMap<>();
        emotionPatterns.put(Pattern.compile("开心|高兴|快乐|不错|很好"), 4);
        emotionPatterns.put(Pattern.compile("一般|还好|正常|平淡"), 3);
        emotionPatterns.put(Pattern.compile("烦|生气|焦虑|压力|难受|崩溃"), 2);
        emotionPatterns.put(Pattern.compile("绝望|痛苦|想死|活不下去"), 1);

        for (Map.Entry<Pattern, Integer> entry : emotionPatterns.entrySet()) {
            if (entry.getKey().matcher(content).find()) {
                return entry.getValue();
            }
        }

        return 3; // 中性
    }

    private void saveDialogueRecord(DialogueRequest request, String scene,
                                    String aiResponse, int emotionScore, long startTime) {
        DialogueRecord record = new DialogueRecord();
        record.setSessionId(request.getSessionId() != null ?
                request.getSessionId() : generateSessionId());
        record.setUserId(request.getUserId());
        record.setDialogueType("general");
        record.setInputContent(request.getContent());
        record.setAiResponse(aiResponse);
        record.setSceneType(scene);
        record.setEmotionScore(emotionScore);
        record.setResponseTimeMs((int) (System.currentTimeMillis() - startTime));
        record.setIsSafetyPassed(1);
        record.setCreateTime(LocalDateTime.now());

        dialogueRecordMapper.insert(record);
    }

    private String getReplyTypeByScene(String scene) {
        Map<String, String> typeMapping = new HashMap<>();
        typeMapping.put("emergency", "guided_choice");
        typeMapping.put("resource_query", "resource_cards");
        typeMapping.put("emotion_sharing", "comforting_text");
        typeMapping.put("question_answering", "informative_text");
        typeMapping.put("exam_stress", "text_only");
        typeMapping.put("group_conflict", "text_only");
        typeMapping.put("career_anxiety", "text_only");

        return typeMapping.getOrDefault(scene, "text_only");
    }

    private void enrichResponseByScene(DialogueResponse response, String scene, String content) {
        // 创建情绪分析
        DialogueResponse.EmotionAnalysis emotionAnalysis = new DialogueResponse.EmotionAnalysis();
        emotionAnalysis.setDetectedEmotion(getDetectedEmotion(content));
        emotionAnalysis.setConfidenceScore(75);
        emotionAnalysis.setKeywords(extractKeywords(content));
        emotionAnalysis.setIntensity(getEmotionIntensity(content));
        emotionAnalysis.setSentiment(getSentiment(content));

        response.setEmotionAnalysis(emotionAnalysis);

        // 创建行动建议
        List<DialogueResponse.ActionItem> actions = new ArrayList<>();

        switch (scene) {
            case "exam_stress":
                response.setResourceHint("学校心理咨询中心提供考试减压工作坊，可前往了解");
                response.setNextStepSuggestion("尝试制定一个复习计划，分解学习任务");

                actions.add(createActionItem("深呼吸练习", "进行5分钟深呼吸缓解紧张", "5分钟", 8));
                actions.add(createActionItem("复习计划", "使用番茄工作法安排复习", "25分钟", 7));
                break;

            case "group_conflict":
                response.setResourceHint("学生事务处提供团队协作指导");
                response.setNextStepSuggestion("尝试组织一次坦诚的小组会议，明确每个人的分工");

                actions.add(createActionItem("沟通技巧", "学习如何表达自己的需求和感受", "10分钟", 9));
                actions.add(createActionItem("冲突解决", "了解基本的冲突解决策略", "15分钟", 8));
                break;

            case "career_anxiety":
                response.setResourceHint("就业指导中心有简历修改和模拟面试服务");
                response.setNextStepSuggestion("预约一次职业规划咨询，明确职业方向");

                actions.add(createActionItem("简历优化", "查看简历优化指南", "20分钟", 8));
                actions.add(createActionItem("模拟面试", "预约模拟面试练习", "30分钟", 9));
                break;

            default:
                response.setNextStepSuggestion("如果需要更多帮助，可以联系学校心理咨询中心");
                actions.add(createActionItem("情绪记录", "记录今天的情绪变化", "5分钟", 5));
        }

        response.setActions(actions);

        // 创建上下文信息
        Map<String, Object> context = new HashMap<>();
        context.put("scene", scene);
        context.put("timestamp", System.currentTimeMillis());
        context.put("emotionScore", estimateEmotionScore(content));
        response.setContext(context);
    }

    private DialogueResponse.ActionItem createActionItem(String title, String description,
                                                         String timeRequired, Integer priority) {
        DialogueResponse.ActionItem action = new DialogueResponse.ActionItem();
        action.setType("micro_action");
        action.setTitle(title);
        action.setDescription(description);
        action.setTimeRequired(timeRequired);
        action.setPriority(priority);
        action.setIcon(getIconByActionType("micro_action"));
        return action;
    }

    private String getIconByActionType(String type) {
        Map<String, String> iconMap = new HashMap<>();
        iconMap.put("micro_action", "💡");
        iconMap.put("resource", "📚");
        iconMap.put("exercise", "🧘");
        return iconMap.getOrDefault(type, "✨");
    }

    private String getDetectedEmotion(String content) {
        content = content.toLowerCase();

        if (content.contains("开心") || content.contains("高兴") || content.contains("快乐")) {
            return "joy";
        } else if (content.contains("焦虑") || content.contains("紧张") || content.contains("压力")) {
            return "anxiety";
        } else if (content.contains("难过") || content.contains("伤心") || content.contains("低落")) {
            return "sadness";
        } else if (content.contains("生气") || content.contains("愤怒") || content.contains("发火")) {
            return "anger";
        } else {
            return "neutral";
        }
    }

    private List<String> extractKeywords(String content) {
        List<String> keywords = new ArrayList<>();
        String[] commonWords = {"今天", "现在", "觉得", "感觉", "有点", "很"};

        // 简单的关键词提取
        String[] words = content.split("[\\s\\p{Punct}]+");
        for (String word : words) {
            if (word.length() > 1 && !Arrays.asList(commonWords).contains(word)) {
                keywords.add(word);
                if (keywords.size() >= 5) break;
            }
        }

        return keywords;
    }

    private String getEmotionIntensity(String content) {
        int score = estimateEmotionScore(content);
        if (score >= 4) return "high";
        if (score == 3) return "medium";
        return "low";
    }

    private String getSentiment(String content) {
        content = content.toLowerCase();

        if (content.contains("开心") || content.contains("高兴") || content.contains("快乐") ||
                content.contains("不错") || content.contains("很好")) {
            return "positive";
        } else if (content.contains("难过") || content.contains("伤心") || content.contains("绝望") ||
                content.contains("痛苦") || content.contains("生气")) {
            return "negative";
        } else {
            return "neutral";
        }
    }

    private DialogueResponse createSafetyWarningResponse() {
        DialogueResponse response = new DialogueResponse();
        response.setResponseId(generateResponseId());
        response.setScene("safety_warning");
        response.setReplyText("为了你的健康和安全，我们建议你联系专业的心理咨询师或拨打心理援助热线。学校心理咨询中心电话：XXX-XXXXXXX");
        response.setReplyType("warning");
        response.setProcessingTime(0L);
        response.setIsSafetyPassed(false);
        response.setSafetyLevel("warning");

        // 创建引导选择项
        List<DialogueResponse.ChoiceOption> choices = new ArrayList<>();
        DialogueResponse.ChoiceOption choice1 = new DialogueResponse.ChoiceOption();
        choice1.setText("联系心理援助热线");
        choice1.setValue("call_hotline");
        choice1.setType("action");
        choice1.setIcon("📞");
        choices.add(choice1);

        DialogueResponse.ChoiceOption choice2 = new DialogueResponse.ChoiceOption();
        choice2.setText("预约学校心理咨询");
        choice2.setValue("book_counseling");
        choice2.setType("resource");
        choice2.setIcon("📅");
        choices.add(choice2);

        response.setChoices(choices);

        return response;
    }

    private DialogueResponse createErrorResponse() {
        DialogueResponse response = new DialogueResponse();
        response.setResponseId(generateResponseId());
        response.setScene("error");
        response.setReplyText("抱歉，我现在遇到了一些技术问题。请稍后再试，或者联系我们的技术支持。");
        response.setReplyType("error");
        response.setProcessingTime(0L);
        response.setIsSafetyPassed(false);
        response.setSafetyLevel("safe");

        return response;
    }

    private String generateResponseId() {
        return "RESP_" + System.currentTimeMillis() + "_" +
                UUID.randomUUID().toString().substring(0, 6);
    }

    private String generateSessionId() {
        return "SESS_" + System.currentTimeMillis() + "_" +
                UUID.randomUUID().toString().substring(0, 8);
    }

    @Override
    public Map<String, Object> getAllSceneTypes() {
        List<SceneRule> rules = sceneRuleMapper.selectList(
                new QueryWrapper<SceneRule>()
                        .select("scene_code", "scene_name", "priority")
                        .eq("is_active", 1)
                        .orderByAsc("scene_code"));

        List<Map<String, Object>> sceneList = rules.stream()
                .map(rule -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("code", rule.getSceneCode());
                    map.put("name", rule.getSceneName());
                    map.put("priority", rule.getPriority());
                    return map;
                })
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("scenes", sceneList);
        result.put("count", sceneList.size());
        result.put("timestamp", System.currentTimeMillis());

        return result;
    }

    @Override
    public Map<String, Object> getDialogueHistory(String userId, int page, int size) {
        QueryWrapper<DialogueRecord> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .orderByDesc("create_time");

        IPage<DialogueRecord> resultPage = dialogueRecordMapper.selectPage(
                new Page<>(page, size), query);

        Map<String, Object> response = new HashMap<>();
        response.put("total", resultPage.getTotal());
        response.put("pages", resultPage.getPages());
        response.put("current", resultPage.getCurrent());
        response.put("size", resultPage.getSize());
        response.put("records", resultPage.getRecords());

        // 分析对话历史
        if (!resultPage.getRecords().isEmpty()) {
            List<DialogueRecord> records = resultPage.getRecords();

            // 最常见的场景
            Map<String, Long> sceneCounts = records.stream()
                    .collect(Collectors.groupingBy(
                            DialogueRecord::getSceneType,
                            Collectors.counting()
                    ));

            // 平均情绪分数
            double avgEmotion = records.stream()
                    .mapToInt(DialogueRecord::getEmotionScore)
                    .average()
                    .orElse(0.0);

            response.put("sceneDistribution", sceneCounts);
            response.put("averageEmotionScore", avgEmotion);
            response.put("totalDialogues", records.size());
        }

        return response;
    }

    @Override
    public DialogueResponse processVoiceDialogue(String userId, String audioBase64, String location) {
        // 这里应该调用语音识别API，简化版直接返回文本处理
        log.info("处理语音对话: userId={}, audioLength={}, location={}",
                userId, audioBase64.length(), location);

        // 模拟语音识别结果
        String recognizedText = "这是模拟的语音识别结果";

        DialogueRequest request = new DialogueRequest();
        request.setUserId(userId);
        request.setContent(recognizedText);
        request.setLocation(location);
        request.setInputType("voice");

        return processDialogue(request);
    }
}