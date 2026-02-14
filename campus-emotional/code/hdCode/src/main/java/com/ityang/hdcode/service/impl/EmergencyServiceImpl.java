package com.ityang.hdcode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ityang.hdcode.dao.entity.EmergencyFlow;
import com.ityang.hdcode.dao.entity.MoodRecord;
import com.ityang.hdcode.dao.entity.UserInfo;
import com.ityang.hdcode.dao.mapper.EmergencyFlowMapper;
import com.ityang.hdcode.dao.mapper.MoodRecordMapper;
import com.ityang.hdcode.dao.mapper.UserInfoMapper;
import com.ityang.hdcode.dto.model.MicroAction;
import com.ityang.hdcode.dto.model.ResourceLink;
import com.ityang.hdcode.dto.request.EmergencyRequest;
import com.ityang.hdcode.dto.response.EmergencyResponse;
import com.ityang.hdcode.service.EmergencyService;
import com.ityang.hdcode.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class EmergencyServiceImpl implements EmergencyService {

    @Autowired
    private EmergencyFlowMapper emergencyFlowMapper;

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired
    private MoodRecordMapper moodRecordMapper;

    @Autowired
    private AIServiceImpl aiService;

    @Override
    @Transactional
    public EmergencyResponse startEmergency(String userId) {
        String sessionId = "EMG_" + System.currentTimeMillis() + "_" +
                UUID.randomUUID().toString().substring(0, 8);

        EmergencyFlow flow = new EmergencyFlow();
        flow.setSessionId(sessionId);
        flow.setUserId(userId);
        flow.setCurrentStep(1);
        flow.setStartTime(LocalDateTime.now());
        flow.setIsCompleted(0);

        emergencyFlowMapper.insert(flow);

        // 更新用户最后使用急救时间
        updateUserEmergencyTime(userId);

        return createStep1Response(sessionId);
    }

    @Override
    @Transactional
    public EmergencyResponse processEmergencyStep(EmergencyRequest request) {
        EmergencyFlow flow = getEmergencyFlow(request.getSessionId());

        if (flow == null) {
            throw new RuntimeException("急救流程不存在或已结束");
        }

        switch (request.getStep()) {
            case 1:
                return processStep1(flow, request);
            case 2:
                return processStep2(flow, request);
            default:
                throw new IllegalArgumentException("无效的步骤: " + request.getStep());
        }
    }

    private EmergencyFlow getEmergencyFlow(String sessionId) {
        QueryWrapper<EmergencyFlow> query = new QueryWrapper<>();
        query.eq("session_id", sessionId)
                .eq("is_completed", 0);
        return emergencyFlowMapper.selectOne(query);
    }

    private EmergencyResponse processStep1(EmergencyFlow flow, EmergencyRequest request) {
        flow.setSelectedEmotion(request.getSelectedEmotion());
        flow.setCurrentStep(2);
        emergencyFlowMapper.updateById(flow);

        return createStep2Response(flow.getSessionId(), request.getSelectedEmotion());
    }

    private EmergencyResponse processStep2(EmergencyFlow flow, EmergencyRequest request) {
        flow.setEmotionDetails(request.getUserInput());

        Map<String, Object> responses = new HashMap<>();
        responses.put("selected_emotion", request.getSelectedEmotion());
        responses.put("emotion_details", request.getUserInput());
        responses.put("step1_time", LocalDateTime.now().toString());

        flow.setUserResponses(JsonUtil.toJson(responses));
        flow.setCurrentStep(3);
        emergencyFlowMapper.updateById(flow);

        return generateEmergencyCard(flow);
    }

    private EmergencyResponse generateEmergencyCard(EmergencyFlow flow) {
        EmergencyResponse response = new EmergencyResponse();
        response.setSessionId(flow.getSessionId());
        response.setCurrentStep(3);

        EmergencyResponse.EmergencyCard card = new EmergencyResponse.EmergencyCard();
        card.setTitle("你的5分钟情绪急救方案");
        card.setComfortText(generateComfortText(flow.getSelectedEmotion(), flow.getEmotionDetails()));
        card.setMicroActions(generateMicroActions(flow.getSelectedEmotion()));
        card.setResources(generateResourceLinks(flow.getSelectedEmotion()));
        card.setFollowupAdvice(generateFollowupAdvice(flow.getUserId()));
        card.setTotalTimeMinutes(5);

        response.setCard(card);

        // 完成流程
        flow.setIsCompleted(1);
        flow.setEndTime(LocalDateTime.now());
        if (flow.getStartTime() != null) {
            flow.setTotalDuration((int) Duration.between(flow.getStartTime(), flow.getEndTime()).getSeconds());
        }
        emergencyFlowMapper.updateById(flow);

        // 记录情绪到日记
        recordEmergencyToMoodDiary(flow);

        return response;
    }

    private void recordEmergencyToMoodDiary(EmergencyFlow flow) {
        MoodRecord record = new MoodRecord();
        record.setUserId(flow.getUserId());
        record.setRecordDate(LocalDate.now());
        record.setRecordTime(LocalDateTime.now());
        record.setMoodScore(mapEmotionToScore(flow.getSelectedEmotion()));
        record.setMoodLabel(flow.getSelectedEmotion());
        record.setMoodNote("情绪急救记录: " + flow.getEmotionDetails());
        record.setTriggerEvent("5分钟情绪急救");

        moodRecordMapper.insert(record);
    }

    private int mapEmotionToScore(String emotion) {
        Map<String, Integer> emotionScores = new HashMap<>();
        emotionScores.put("anxiety_extreme", 2);
        emotionScores.put("depression", 2);
        emotionScores.put("anger_extreme", 2);
        emotionScores.put("confusion", 3);
        emotionScores.put("stress", 3);
        emotionScores.put("loneliness", 3);
        return emotionScores.getOrDefault(emotion, 3);
    }

    private String generateComfortText(String emotion, String details) {
        Map<String, String> templates = new HashMap<>();
        templates.put("anxiety_extreme",
                "我完全理解你现在感到极度焦虑，这种紧绷的感觉确实很难受。深呼吸，我们一步一步来。");
        templates.put("depression",
                "感受到你的情绪低落，这种沉重的心情我明白。给自己一点温柔，我们慢慢处理。");
        templates.put("anger_extreme",
                "生气是正常的情绪，这说明你在乎这件事。我们来看看如何更好地表达和应对。");
        templates.put("confusion",
                "迷茫的时候确实让人不安，没关系，我们可以一起理清思路。");
        templates.put("stress",
                "压力大的时候感觉被压得喘不过气，我理解这种感觉。我们先放松一下。");
        templates.put("loneliness",
                "孤独感袭来的时候确实难受，但请记住，我会在这里陪伴你。");

        String baseText = templates.getOrDefault(emotion,
                "我感受到你现在的心情很复杂，这种时候确实不容易。");

        if (details != null && !details.trim().isEmpty()) {
            return baseText + " 关于\"" + details + "\"，我们可以这样应对：";
        }

        return baseText;
    }

    private List<MicroAction> generateMicroActions(String emotion) {
        List<MicroAction> actions = new ArrayList<>();

        // 通用行动
        actions.add(createMicroAction("深呼吸放松",
                "找一个舒适位置坐下，闭眼深呼吸：吸气4秒→屏气4秒→呼气6秒，重复5次", 2, "breathing"));

        if (emotion.contains("anxiety") || emotion.contains("stress")) {
            actions.add(createMicroAction("书写释放",
                    "拿出纸笔，写下让你焦虑的3件事，然后写下1件你现在可以控制的小事", 3, "writing"));
            actions.add(createMicroAction("感官接地",
                    "观察周围：说出5件看到的东西、4件能触摸的东西、3件听到的声音、2件闻到的气味、1件尝到的味道", 3, "mindfulness"));
        }

        if (emotion.contains("depression") || emotion.contains("loneliness")) {
            actions.add(createMicroAction("微行动启动",
                    "给自己倒一杯温水，慢慢喝完，感受温暖从喉咙到胃部的感觉", 1, "movement"));
            actions.add(createMicroAction("感恩练习",
                    "写下今天发生的3件小事（无论多微小），让你感到一丝温暖或希望", 2, "writing"));
        }

        if (emotion.contains("anger")) {
            actions.add(createMicroAction("能量释放",
                    "找一个安全的地方：用力握拳5秒然后放松，重复3次；或者原地踏步30秒", 1, "movement"));
            actions.add(createMicroAction("暂停空间",
                    "立即离开当前环境，到走廊或户外走2分钟，只关注呼吸和脚步", 2, "breathing"));
        }

        return actions;
    }

    private MicroAction createMicroAction(String title, String description, int minutes, String type) {
        MicroAction action = new MicroAction();
        action.setTitle(title);
        action.setDescription(description);
        action.setEstimatedMinutes(minutes);
        action.setType(type);
        return action;
    }

    private List<ResourceLink> generateResourceLinks(String emotion) {
        List<ResourceLink> links = new ArrayList<>();

        // 通用紧急资源
        links.add(createResourceLink("24小时心理援助热线", "400-161-9995",
                "全国心理援助热线，24小时免费服务", "phone", ""));
        links.add(createResourceLink("学校心理咨询中心", "XXX-XXXXXXX",
                "预约一对一心理咨询（工作时间：周一至周五 9:00-17:00）", "phone", "/resources/psychology"));

        if (emotion.contains("anxiety") || emotion.contains("stress")) {
            links.add(createResourceLink("考试减压工作坊", "心理健康中心",
                    "每周三下午2点，学习应对考试焦虑的技巧", "workshop", "/resources/workshops"));
        }

        if (emotion.contains("depression") || emotion.contains("loneliness")) {
            links.add(createResourceLink("心理支持小组", "团体辅导室",
                    "每周五晚7点，与有类似经历的同学交流分享", "group", "/resources/groups"));
        }

        if (emotion.contains("anger") || emotion.contains("conflict")) {
            links.add(createResourceLink("情绪管理讲座", "学生活动中心",
                    "学习情绪识别与表达技巧", "lecture", "/resources/lectures"));
        }

        return links;
    }

    private ResourceLink createResourceLink(String title, String contact,
                                            String description, String type, String url) {
        ResourceLink link = new ResourceLink();
        link.setTitle(title);
        link.setContact(contact);
        link.setDescription(description);
        link.setType(type);
        link.setWebsite(url); // 使用 website 字段而不是 url

        // 设置其他必要字段
        link.setId(UUID.randomUUID().toString().substring(0, 8));
        link.setUrgencyLevel("normal");
        link.setIsFree(true);
        link.setAvailability("available");

        return link;
    }

    private String generateFollowupAdvice(String userId) {
        return "建议1-2小时后回顾情绪变化。如需进一步支持：" +
                "\n1. 可记录今日情绪日记" +
                "\n2. 预约心理咨询" +
                "\n3. 参加相关心理工作坊";
    }

    private EmergencyResponse createStep1Response(String sessionId) {
        EmergencyResponse response = new EmergencyResponse();
        response.setSessionId(sessionId);
        response.setCurrentStep(1);
        response.setQuestion("此刻感觉如何？");

        List<EmergencyResponse.EmotionOption> options = Arrays.asList(
                new EmergencyResponse.EmotionOption("极度焦虑", "anxiety_extreme", "😰"),
                new EmergencyResponse.EmotionOption("情绪低落", "depression", "😔"),
                new EmergencyResponse.EmotionOption("非常生气", "anger_extreme", "😠"),
                new EmergencyResponse.EmotionOption("茫然无措", "confusion", "😵"),
                new EmergencyResponse.EmotionOption("压力山大", "stress", "😫"),
                new EmergencyResponse.EmotionOption("孤独无助", "loneliness", "😞")
        );

        response.setOptions(options);
        response.setInputHint("点击选择，AI将为你生成急救方案");

        return response;
    }

    private EmergencyResponse createStep2Response(String sessionId, String emotion) {
        EmergencyResponse response = new EmergencyResponse();
        response.setSessionId(sessionId);
        response.setCurrentStep(2);

        Map<String, String> questions = new HashMap<>();
        questions.put("anxiety_extreme", "这种焦虑主要来自什么方面？");
        questions.put("depression", "愿意具体说说为什么感到低落吗？");
        questions.put("anger_extreme", "是什么事情让你感到生气？");
        questions.put("confusion", "是什么让你感到迷茫无措？");
        questions.put("stress", "当前最大的压力来源是什么？");
        questions.put("loneliness", "是什么让你感到孤独无助？");

        response.setQuestion(questions.getOrDefault(emotion, "可以多描述一下你的感受吗？"));
        response.setInputHint("简单描述即可，我们会根据你的情况定制方案");

        return response;
    }

    private void updateUserEmergencyTime(String userId) {
        UserInfo user = userInfoMapper.selectById(userId);
        if (user != null) {
            user.setLastEmergencyTime(LocalDateTime.now());
            userInfoMapper.updateById(user);
        }
    }

    @Override
    public EmergencyResponse getEmergencyStatus(String sessionId) {
        EmergencyFlow flow = getEmergencyFlow(sessionId);
        if (flow == null) {
            throw new RuntimeException("急救流程不存在或已结束");
        }

        EmergencyResponse response = new EmergencyResponse();
        response.setSessionId(sessionId);
        response.setCurrentStep(flow.getCurrentStep());

        if (flow.getCurrentStep() == 1) {
            return createStep1Response(sessionId);
        } else if (flow.getCurrentStep() == 2) {
            return createStep2Response(sessionId, flow.getSelectedEmotion());
        } else {
            return generateEmergencyCard(flow);
        }
    }

    @Override
    public void cancelEmergency(String sessionId) {
        EmergencyFlow flow = getEmergencyFlow(sessionId);
        if (flow != null) {
            flow.setIsCompleted(2); // 2表示取消
            flow.setEndTime(LocalDateTime.now());
            emergencyFlowMapper.updateById(flow);
        }
    }

    @Override
    public Object getEmergencyHistory(String userId, int page, int size) {
        QueryWrapper<EmergencyFlow> query = new QueryWrapper<>();
        query.eq("user_id", userId)
                .eq("is_completed", 1)
                .orderByDesc("end_time");

        return emergencyFlowMapper.selectPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                query
        );
    }
}