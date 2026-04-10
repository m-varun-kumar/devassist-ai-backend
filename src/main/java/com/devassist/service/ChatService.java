package com.devassist.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import com.devassist.dto.ChatHistoryResponse;
import com.devassist.model.ChatMessage;
import com.devassist.model.User;
import com.devassist.repository.ChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatService {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private AIService aiService;

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    // ✅ SEND MESSAGE — updated to pass history
    public String processMessage(String userMessage, String type, User user) {

        Bucket bucket = getBucket(user.getEmail());
        if (!bucket.tryConsume(1)) {
            throw new RuntimeException(
                    "Rate limit exceeded. You can send 20 messages per minute. Please wait."
            );
        }

        if (userMessage == null || userMessage.isBlank()) {
            throw new RuntimeException("Message cannot be empty.");
        }
        if (userMessage.length() > 3000) {
            throw new RuntimeException("Message too long. Max 3000 characters.");
        }

        // ✅ NEW — load last 10 messages as context
        List<ChatMessage> history = chatRepository
                .findTop10ByUserOrderByCreatedAtAsc(user);

        // ✅ Pass history to AI
        String aiReply = aiService.getResponse(userMessage.trim(), type, history);

        // Save new message to DB
        ChatMessage chat = new ChatMessage();
        chat.setUserMessage(userMessage.trim());
        chat.setAiResponse(aiReply);
        chat.setUser(user);
        chatRepository.save(chat);

        return aiReply;
    }

    private Bucket getBucket(String email) {
        return buckets.computeIfAbsent(email, k ->
                Bucket.builder()
                        .addLimit(Bandwidth.classic(
                                20,
                                Refill.greedy(20, Duration.ofMinutes(1))
                        ))
                        .build()
        );
    }

    public List<ChatHistoryResponse> getUserChats(User user, int page, int size) {
        return chatRepository
                .findByUser(user, PageRequest.of(page, Math.min(size, 50)))
                .getContent()
                .stream()
                .map(chat -> new ChatHistoryResponse(
                        chat.getUserMessage(),
                        chat.getAiResponse(),
                        chat.getCreatedAt()
                ))
                .toList();
    }

    public void clearUserChats(User user) {
        chatRepository.deleteByUser(user);
    }
}