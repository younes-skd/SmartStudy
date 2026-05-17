package com.example.smartstudy.data.remote.model;

import java.util.List;

public class OllamaRequest {
    private String model;
    private List<Message> messages;
    private boolean stream;
    private String format;

    public OllamaRequest(String model, List<Message> messages, boolean stream) {
        this.model = model;
        this.messages = messages;
        this.stream = stream;
    }

    public OllamaRequest(String model, List<Message> messages, boolean stream, String format) {
        this.model = model;
        this.messages = messages;
        this.stream = stream;
        this.format = format;
    }

    public static class Message {
        private String role;
        private String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
