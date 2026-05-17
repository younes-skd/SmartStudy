package com.example.smartstudy.ui.chat;

public class ChatReplyEvent {
    private final String text;
    private final long timestamp;

    public ChatReplyEvent(String text, long timestamp) {
        this.text = text;
        this.timestamp = timestamp;
    }

    public String getText() {
        return text;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
