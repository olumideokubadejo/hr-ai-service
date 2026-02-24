package com.sabi.ai.provider;

import com.sabi.ai.model.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Abstract interface for AI providers (OpenAI, Anthropic, Azure, etc.)
 */
public interface AIProvider {
    
    /**
     * Generate a chat completion
     */
    Mono<ChatResponse> chat(ChatRequest request);
    
    /**
     * Stream a chat completion
     */
    Flux<ChatStreamChunk> streamChat(ChatRequest request);
    
    /**
     * Generate text embeddings
     */
    Mono<EmbeddingResponse> embed(String text);
    
    /**
     * Generate batch embeddings
     */
    Mono<List<EmbeddingResponse>> embedBatch(List<String> texts);
    
    /**
     * Complete a prompt (simpler than chat)
     */
    Mono<CompletionResponse> complete(String prompt, Map<String, Object> params);
    
    /**
     * Parse/extract structured data from text
     */
    Mono<Map<String, Object>> extractStructuredData(String text, String schema);
    
    /**
     * Analyze sentiment of text
     */
    Mono<SentimentAnalysis> analyzeSentiment(String text);
    
    /**
     * Summarize text
     */
    Mono<String> summarize(String text, int maxLength);
    
    /**
     * Translate text
     */
    Mono<String> translate(String text, String fromLang, String toLang);
    
    /**
     * Generate image from text (if supported)
     */
    Mono<ImageResponse> generateImage(String prompt);
    
    /**
     * Get provider name
     */
    String getName();
    
    /**
     * Check if provider is available
     */
    boolean isAvailable();
    
    /**
     * Get provider capabilities
     */
    ProviderCapabilities getCapabilities();
    
    /**
     * Get usage statistics
     */
    UsageStats getUsageStats();
}