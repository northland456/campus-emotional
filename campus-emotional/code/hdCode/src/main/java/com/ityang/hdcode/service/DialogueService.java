package com.ityang.hdcode.service;

import com.ityang.hdcode.dto.request.DialogueRequest;

public interface DialogueService {
    /**
     * 处理对话请求
     */
    Object processDialogue(DialogueRequest request);

    /**
     * 获取所有场景类型
     */
    Object getAllSceneTypes();

    /**
     * 获取对话历史
     */
    Object getDialogueHistory(String userId, int page, int size);

    /**
     * 处理语音对话
     */
    Object processVoiceDialogue(String userId, String audioBase64, String location);
}
