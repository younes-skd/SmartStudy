package com.example.smartstudy.domain.model;

public class ChatMessage {
    private final String content;
    private final boolean isUser;
    private final long timestamp;

    public ChatMessage(String content, boolean isUser, long timestamp) {
        this.content = content;
        this.isUser = isUser;
        this.timestamp = timestamp;
    }

    public String getContent() { return content; }
    public boolean isUser() { return isUser; }
    public long getTimestamp() { return timestamp; }
}
