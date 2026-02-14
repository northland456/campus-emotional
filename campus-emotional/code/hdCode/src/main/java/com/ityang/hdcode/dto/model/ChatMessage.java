package com.ityang.hdcode.dto.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class ChatMessage {
    private String messageId;
    private String sessionId;
    private String conversationId;

    // 消息内容
    private String sender; // user/assistant/system
    private String content;
    private String contentType; // text/image/voice/choices/actions

    // 消息类型
    private String messageType; // question/answer/suggestion/action/feedback

    // 富媒体内容
    private List<Attachment> attachments;
    private List<QuickReply> quickReplies;
    private List<ActionButton> actionButtons;

    // 上下文
    private String contextId;
    private List<String> referencedMessages;
    private Map<String, Object> metadata;

    // 状态
    private LocalDateTime sendTime;
    private LocalDateTime receiveTime;
    private LocalDateTime readTime;
    private MessageStatus status;

    // 交互
    private List<Reaction> reactions;
    private List<Feedback> feedbacks;

    // AI相关
    private String aiModel;
    private Double confidence;
    private List<String> alternatives;

    @Data
    public static class Attachment {
        private String type; // image/audio/video/file
        private String url;
        private String thumbnailUrl;
        private String name;
        private Long size;
        private String mimeType;
        private Map<String, Object> metadata;
    }

    @Data
    public static class QuickReply {
        private String text;
        private String value;
        private String type; // text/payload/url
        private Map<String, Object> payload;
        private String icon;
    }

    @Data
    public static class ActionButton {
        private String text;
        private String action; // postback/url/share
        private String value;
        private String style; // primary/secondary/link
        private String icon;
    }

    public enum MessageStatus {
        SENDING,
        SENT,
        DELIVERED,
        READ,
        FAILED
    }

    @Data
    public static class Reaction {
        private String userId;
        private String emoji;
        private LocalDateTime time;
    }

    @Data
    public static class Feedback {
        private String userId;
        private String type; // helpful/not_helpful/like/dislike
        private String comment;
        private Integer rating; // 1-5
        private LocalDateTime time;
    }
}