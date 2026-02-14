package com.ityang.hdcode.dto.model;


// 资源类型枚举
public enum ResourceType {
    PHONE("电话热线"),
    WEBSITE("网站资源"),
    WORKSHOP("工作坊"),
    GROUP("支持小组"),
    LECTURE("讲座"),
    PERSON("联系人"),
    BOOK("书籍"),
    APP("手机应用"),
    TOOL("工具");

    private final String description;

    ResourceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}