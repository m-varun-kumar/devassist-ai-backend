package com.devassist.controller;

import com.devassist.dto.ChatHistoryResponse;
import com.devassist.dto.ChatRequest;
import com.devassist.dto.ChatResponse;
import com.devassist.model.User;
import com.devassist.repository.UserRepository;
import com.devassist.security.JwtUtil;
import com.devassist.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/chat")
@CrossOrigin
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;  // ✅ THIS WAS MISSING — add this line

    @PostMapping
    public ChatResponse chat(
            @RequestBody ChatRequest request,
            @RequestHeader("Authorization") String authHeader
    ) {
        String email = extractEmail(authHeader);
        User user = getUser(email);

        String reply = chatService.processMessage(
                request.getMessage(),
                request.getType(),
                user
        );

        return new ChatResponse(reply);
    }

    @GetMapping("/history")
    public List<ChatHistoryResponse> getHistory(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        String email = extractEmail(authHeader);
        User user = getUser(email);
        return chatService.getUserChats(user, page, size);
    }

    @DeleteMapping("/clear")
    public String clearChats(
            @RequestHeader("Authorization") String authHeader
    ) {
        String email = extractEmail(authHeader);
        User user = getUser(email);
        chatService.clearUserChats(user);
        return "User chats deleted";
    }

    private String extractEmail(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or Invalid Authorization Header");
        }
        String token = authHeader.substring(7);
        return jwtUtil.extractUsername(token);  // ✅ now works — jwtUtil is injected
    }

    private User getUser(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        return user;
    }
}