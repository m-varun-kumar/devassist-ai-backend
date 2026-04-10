package com.devassist.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ FIXED (LAZY + JSON SAFE)
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String userMessage;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aiResponse;

    // ✅ NEW FIELD (timestamp)
    private Long createdAt;

    public ChatMessage(){}

    @PrePersist
    public void onCreate() {
        this.createdAt = System.currentTimeMillis();
    }

    public Long getId() { return id; }

    public String getUserMessage() { return userMessage; }
    public void setUserMessage(String userMessage) { this.userMessage = userMessage; }

    public String getAiResponse() { return aiResponse; }
    public void setAiResponse(String aiResponse) { this.aiResponse = aiResponse; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Long getCreatedAt() { return createdAt; }
}