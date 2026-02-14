package com.ityang.hdcode.dto.model;

// 微行动类型枚举
public enum MicroActionType {
    BREATHING("呼吸练习"),
    WRITING("书写练习"),
    MOVEMENT("身体活动"),
    MINDFULNESS("正念练习"),
    CONNECTION("连接他人"),
    GRATITUDE("感恩练习"),
    SENSORY("感官练习");

    private final String description;

    MicroActionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}