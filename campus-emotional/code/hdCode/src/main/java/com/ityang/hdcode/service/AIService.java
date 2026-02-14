package com.ityang.hdcode.service;

public interface AIService {
    /**
     * 生成AI回复
     */
    String generateResponse(String prompt, String userInput);

    /**
     * 场景识别
     */
    String recognizeScene(String content, String location);

    /**
     * 获取场景对应的Prompt
     */
    String getPromptByScene(String sceneCode);
}