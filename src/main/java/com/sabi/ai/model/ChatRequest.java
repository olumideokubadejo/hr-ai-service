package com.sabi.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    
    @NotBlank(message = "Message is required")
    @Size(max = 5000, message = "Message too long")
    private String message;
    
    private List<ChatMessage> history;
    private String systemPrompt;
    private String userId;
    private String sessionId;
    private String model;
    private Double temperature;
    private Integer maxTokens;
    private Map<String, Object> context;
    private boolean stream;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        private Role role;
        private String content;
        private String name;
        private Map<String, Object> metadata;
        
        public enum Role {
            SYSTEM, USER, ASSISTANT, FUNCTION
        }
    }
}