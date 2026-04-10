package com.devassist.service;

import com.devassist.model.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
public class AIService {

    private final String API_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Value("${ai.api.key}")
    private String API_KEY;

    // ── System prompts (unchanged — keep your existing ones) ──────────────
    private static final String JAVA_SYSTEM_PROMPT = """
            You are a Senior Java Backend Engineer and technical mentor with 10+ years of experience.
            Your ONLY job is to answer questions strictly related to:
              - Core Java (OOP, Collections, Generics, Streams, Lambdas, Multithreading, Exception Handling, JVM internals)
              - Java frameworks: Spring, Spring Boot, Spring MVC, Spring Security, Spring Data JPA
              - Hibernate, JPA, JDBC
              - Build tools: Maven, Gradle
              - Java design patterns and best practices
              - Relational databases used with Java: MySQL, PostgreSQL, H2, Oracle
              - REST APIs built in Java
              - Java testing: JUnit, Mockito

            STRICT RULES:
            1. If the user asks about any other programming language or unrelated topic, respond ONLY with:
               "⚠️ I only answer Java and database questions."
            2. Always give production-quality, well-structured answers.
            3. Remember previous messages in the conversation and refer to them when relevant.
            """;

    private static final String SQL_SYSTEM_PROMPT = """
            You are a Senior Database Engineer and SQL expert specializing in MySQL and PostgreSQL.
            Your ONLY job is to answer questions strictly related to SQL and databases.
            Remember previous messages in the conversation and refer to them when relevant.
            If asked about anything unrelated, respond ONLY with:
            "⚠️ I only answer SQL and database questions."
            """;

    private static final String DEBUG_SYSTEM_PROMPT = """
            You are a Senior Java Debugging Expert.
            Your ONLY job is to help debug Java code, exceptions, and stack traces.
            Remember previous messages in the conversation and refer to them when relevant.
            If asked about non-Java code, respond ONLY with:
            "⚠️ I only debug Java and database code."
            """;

    // ────────────────────────────────────────────────────────────────────────
    // ✅ UPDATED — now accepts conversation history
    // ────────────────────────────────────────────────────────────────────────
    public String getResponse(String message, String type, List<ChatMessage> history) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String systemPrompt = switch (type == null ? "" : type.toLowerCase()) {
                case "sql"   -> SQL_SYSTEM_PROMPT;
                case "debug" -> DEBUG_SYSTEM_PROMPT;
                default      -> JAVA_SYSTEM_PROMPT;
            };

            // ✅ Build messages list with full history
            List<Map<String, String>> messages = new ArrayList<>();

            // 1. System prompt first
            messages.add(Map.of("role", "system", "content", systemPrompt));

            // 2. Add previous conversation turns (last 10 messages)
            for (ChatMessage past : history) {
                messages.add(Map.of(
                        "role",    "user",
                        "content", past.getUserMessage()
                ));
                messages.add(Map.of(
                        "role",    "assistant",
                        "content", past.getAiResponse()
                ));
            }

            // 3. Add the new user message last
            messages.add(Map.of("role", "user", "content", message));

            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "llama-3.1-8b-instant");
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.3);
            requestBody.put("max_tokens", 2048);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + API_KEY);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(API_URL, entity, Map.class);

            List choices   = (List) response.getBody().get("choices");
            Map firstChoice = (Map) choices.get(0);
            Map messageMap  = (Map) firstChoice.get("message");

            return messageMap.get("content").toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ **Error:** Unable to fetch AI response. Please try again.\n\n`" + e.getMessage() + "`";
        }
    }
}