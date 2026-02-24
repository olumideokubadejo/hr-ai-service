package com.sabi.ai.provider;

import com.sabi.ai.config.AIConfig;
import com.sabi.ai.model.*;
import com.theokanning.openai.OpenAiService;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.embedding.EmbeddingRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OpenAIProvider implements AIProvider {
    
    private final OpenAiService openAiService;
    private final AIConfig.OpenAIConfig config;
    private UsageStats usageStats = new UsageStats();
    
    public OpenAIProvider(AIConfig aiConfig) {
        this.config = aiConfig.getProviders().getOpenai();
        this.openAiService = new OpenAiService(config.getApiKey(), 
            Duration.ofSeconds(60));
        log.info("OpenAI provider initialized with model: {}", 
            config.getModel().getChat());
    }
    
    @Override
    public Mono<ChatResponse> chat(ChatRequest request) {
        return Mono.fromCallable(() -> {
            List<ChatMessage> messages = new ArrayList<>();
            
            // Add system prompt
            String systemPrompt = request.getSystemPrompt() != null ? 
                request.getSystemPrompt() : 
                "You are a helpful AI assistant for an HR management system.";
            messages.add(new ChatMessage(ChatMessageRole.SYSTEM.value(), systemPrompt));
            
            // Add history if provided
            if (request.getHistory() != null) {
                for (ChatRequest.ChatMessage msg : request.getHistory()) {
                    messages.add(new ChatMessage(
                        msg.getRole().toString().toLowerCase(),
                        msg.getContent()
                    ));
                }
            }
            
            // Add current message
            messages.add(new ChatMessage(ChatMessageRole.USER.value(), 
                request.getMessage()));
            
            ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                .model(request.getModel() != null ? request.getModel() : 
                    config.getModel().getChat())
                .messages(messages)
                .temperature(request.getTemperature() != null ? 
                    request.getTemperature() : config.getTemperature())
                .maxTokens(request.getMaxTokens() != null ? 
                    request.getMaxTokens() : config.getMaxTokens())
                .build();
            
            var result = openAiService.createChatCompletion(completionRequest);
            
            // Update usage stats
            if (result.getUsage() != null) {
                usageStats.addTokensUsed(result.getUsage().getTotalTokens());
                usageStats.incrementRequestCount();
            }
            
            String response = result.getChoices().get(0).getMessage().getContent();
            
            return ChatResponse.builder()
                .message(response)
                .model(result.getModel())
                .tokensUsed(result.getUsage() != null ? 
                    result.getUsage().getTotalTokens() : 0)
                .finishReason(result.getChoices().get(0).getFinishReason())
                .build();
        });
    }
    
    @Override
    public Flux<ChatStreamChunk> streamChat(ChatRequest request) {
        // Implementation for streaming responses
        return Flux.create(sink -> {
            try {
                List<ChatMessage> messages = new ArrayList<>();
                messages.add(new ChatMessage(ChatMessageRole.SYSTEM.value(), 
                    request.getSystemPrompt() != null ? request.getSystemPrompt() : 
                    "You are a helpful AI assistant."));
                messages.add(new ChatMessage(ChatMessageRole.USER.value(), 
                    request.getMessage()));
                
                ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                    .model(config.getModel().getChat())
                    .messages(messages)
                    .stream(true)
                    .build();
                
                openAiService.streamChatCompletion(completionRequest)
                    .doOnNext(chunk -> {
                        if (!chunk.getChoices().isEmpty()) {
                            String content = chunk.getChoices().get(0)
                                .getMessage().getContent();
                            if (content != null) {
                                sink.next(ChatStreamChunk.builder()
                                    .content(content)
                                    .build());
                            }
                        }
                    })
                    .doOnComplete(sink::complete)
                    .doOnError(sink::error)
                    .subscribe();
            } catch (Exception e) {
                sink.error(e);
            }
        });
    }
    
    @Override
    public Mono<EmbeddingResponse> embed(String text) {
        return Mono.fromCallable(() -> {
            EmbeddingRequest embeddingRequest = EmbeddingRequest.builder()
                .model(config.getModel().getEmbedding())
                .input(List.of(text))
                .build();
            
            var result = openAiService.createEmbeddings(embeddingRequest);
            
            return EmbeddingResponse.builder()
                .embedding(result.getData().get(0).getEmbedding()
                    .stream()
                    .map(Double::floatValue)
                    .toArray(Float[]::new))
                .model(result.getModel())
                .tokensUsed(result.getUsage().getTotalTokens())
                .build();
        });
    }
    
    @Override
    public Mono<List<EmbeddingResponse>> embedBatch(List<String> texts) {
        return Mono.fromCallable(() -> {
            EmbeddingRequest embeddingRequest = EmbeddingRequest.builder()
                .model(config.getModel().getEmbedding())
                .input(texts)
                .build();
            
            var result = openAiService.createEmbeddings(embeddingRequest);
            
            return result.getData().stream()
                .map(data -> EmbeddingResponse.builder()
                    .embedding(data.getEmbedding()
                        .stream()
                        .map(Double::floatValue)
                        .toArray(Float[]::new))
                    .model(result.getModel())
                    .build())
                .collect(Collectors.toList());
        });
    }
    
    @Override
    public Mono<CompletionResponse> complete(String prompt, Map<String, Object> params) {
        ChatRequest request = ChatRequest.builder()
            .message(prompt)
            .context(params)
            .build();
        
        return chat(request)
            .map(chatResponse -> CompletionResponse.builder()
                .text(chatResponse.getMessage())
                .model(chatResponse.getModel())
                .tokensUsed(chatResponse.getTokensUsed())
                .build());
    }
    
    @Override
    public Mono<Map<String, Object>> extractStructuredData(String text, String schema) {
        String prompt = String.format(
            "Extract structured data from the following text according to this schema: %s\n\n" +
            "Text: %s\n\n" +
            "Return only valid JSON matching the schema.",
            schema, text
        );
        
        return complete(prompt, Map.of("format", "json"))
            .map(response -> {
                // Parse JSON response
                try {
                    return parseJson(response.getText());
                } catch (Exception e) {
                    log.error("Failed to parse structured data: {}", e.getMessage());
                    return Map.of("error", "Failed to extract structured data");
                }
            });
    }
    
    @Override
    public Mono<SentimentAnalysis> analyzeSentiment(String text) {
        String prompt = "Analyze the sentiment of the following text. " +
            "Return sentiment (positive/negative/neutral) and confidence score (0-1):\n\n" + 
            text;
        
        return complete(prompt, null)
            .map(response -> {
                // Parse sentiment from response
                return SentimentAnalysis.builder()
                    .sentiment(extractSentiment(response.getText()))
                    .confidence(0.85f) // Would need more sophisticated parsing
                    .build();
            });
    }
    
    @Override
    public Mono<String> summarize(String text, int maxLength) {
        String prompt = String.format(
            "Summarize the following text in maximum %d words:\n\n%s",
            maxLength, text
        );
        
        return complete(prompt, null)
            .map(CompletionResponse::getText);
    }
    
    @Override
    public Mono<String> translate(String text, String fromLang, String toLang) {
        String prompt = String.format(
            "Translate the following text from %s to %s:\n\n%s",
            fromLang, toLang, text
        );
        
        return complete(prompt, null)
            .map(CompletionResponse::getText);
    }
    
    @Override
    public Mono<ImageResponse> generateImage(String prompt) {
        // OpenAI DALL-E integration
        return Mono.error(new UnsupportedOperationException(
            "Image generation not yet implemented"));
    }
    
    @Override
    public String getName() {
        return "OpenAI";
    }
    
    @Override
    public boolean isAvailable() {
        return config.isEnabled() && config.getApiKey() != null && 
            !config.getApiKey().isEmpty();
    }
    
    @Override
    public ProviderCapabilities getCapabilities() {
        return ProviderCapabilities.builder()
            .chat(true)
            .streaming(true)
            .embeddings(true)
            .imageGeneration(true)
            .functionCalling(true)
            .maxTokens(config.getMaxTokens())
            .models(List.of(
                config.getModel().getChat(),
                config.getModel().getEmbedding(),
                config.getModel().getCompletion()
            ))
            .build();
    }
    
    @Override
    public UsageStats getUsageStats() {
        return usageStats;
    }
    
    private Map<String, Object> parseJson(String json) {
        // Implement JSON parsing
        return Map.of();
    }
    
    private String extractSentiment(String text) {
        if (text.toLowerCase().contains("positive")) return "positive";
        if (text.toLowerCase().contains("negative")) return "negative";
        return "neutral";
    }
}