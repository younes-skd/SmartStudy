package com.example.smartstudy.data.remote.model;

import com.google.gson.annotations.SerializedName;

public class OllamaResponse {
    @SerializedName("model")
    private String model;
    
    @SerializedName("message")
    private Message message;
    
    @SerializedName("done")
    private boolean done;

    public Message getMessage() {
        return message;
    }

    public boolean isDone() {
        return done;
    }

    public static class Message {
        @SerializedName("role")
        private String role;
        
        @SerializedName("content")
        private String content;

        public String getContent() {
            return content;
        }

        public String getRole() {
            return role;
        }
    }
}
