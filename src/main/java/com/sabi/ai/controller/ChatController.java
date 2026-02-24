package com.sabi.ai.controller;

import com.sabi.ai.dto.ChatRequestDto;
import com.sabi.ai.dto.ChatResponseDto;
import com.sabi.ai.service.ChatService;
import com.sabi.ai.service.RateLimitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "AI Chat endpoints")
@SecurityRequirement(name = "bearer-jwt")
public class ChatController {
    
    private final ChatService chatService;
    private final RateLimitService rateLimitService;
    
    @PostMapping
    @Operation(summary = "Send a chat message")
    public Mono<ResponseEntity<ChatResponseDto>> chat(
            @Valid @RequestBody ChatRequestDto request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId) {
        
        // Check rate limit
        if (!rateLimitService.allowRequest(userId, "chat")) {
            return Mono.just(ResponseEntity.status(429)
                .body(ChatResponseDto.error("Rate limit exceeded. Please try again later.")));
        }
        
        return chatService.processChat(request, userId, tenantId)
            .map(ResponseEntity::ok)
            .onErrorResume(error -> {
                log.error("Chat error: {}", error.getMessage());
                return Mono.just(ResponseEntity.status(500)
                    .body(ChatResponseDto.error("An error occurred processing your request")));
            });
    }
    
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Stream a chat response")
    public Flux<ChatResponseDto.StreamChunk> streamChat(
            @Valid @RequestBody ChatRequestDto request,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId) {
        
        if (!rateLimitService.allowRequest(userId, "chat")) {
            return Flux.just(ChatResponseDto.StreamChunk.error("Rate limit exceeded"));
        }
        
        return chatService.streamChat(request, userId, tenantId)
            .onErrorResume(error -> {
                log.error("Stream chat error: {}", error.getMessage());
                return Flux.just(ChatResponseDto.StreamChunk.error(error.getMessage()));
            });
    }
    
    @GetMapping("/history")
    @Operation(summary = "Get chat history for user")
    public Mono<ResponseEntity<?>> getChatHistory(
            @RequestHeader(value = "X-User-Id") String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        return chatService.getChatHistory(userId, page, size)
            .map(ResponseEntity::ok);
    }
    
    @DeleteMapping("/history")
    @Operation(summary = "Clear chat history")
    public Mono<ResponseEntity<?>> clearHistory(
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return chatService.clearChatHistory(userId)
            .then(Mono.just(ResponseEntity.ok()
                .body(new MessageResponse("Chat history cleared"))));
    }
    
    @PostMapping("/feedback")
    @Operation(summary = "Submit feedback for a chat response")
    public Mono<ResponseEntity<?>> submitFeedback(
            @RequestBody FeedbackRequest feedback,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return chatService.saveFeedback(feedback, userId)
            .then(Mono.just(ResponseEntity.ok()
                .body(new MessageResponse("Feedback received. Thank you!"))));
    }
    
    @Data
    @AllArgsConstructor
    static class MessageResponse {
        private String message;
    }
    
    @Data
    static class FeedbackRequest {
        private String messageId;
        private boolean helpful;
        private String comment;
    }
}