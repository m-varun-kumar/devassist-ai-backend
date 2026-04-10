package com.devassist.dto;

public class ChatHistoryResponse {

    private String userMessage;
    private String aiResponse;
    private Long createdAt;

    public ChatHistoryResponse(String userMessage, String aiResponse, Long createdAt) {
        this.userMessage = userMessage;
        this.aiResponse = aiResponse;
        this.createdAt = createdAt;
    }

    public String getUserMessage() { return userMessage; }
    public String getAiResponse() { return aiResponse; }
    public Long getCreatedAt() { return createdAt; }
}