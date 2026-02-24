package com.sabi.ai.controller;

import com.sabi.ai.dto.*;
import com.sabi.ai.service.HRAssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/hr")
@RequiredArgsConstructor
@Tag(name = "HR Assistant", description = "HR-specific AI features")
public class HRAssistantController {
    
    private final HRAssistantService hrAssistantService;
    
    @PostMapping("/resume/parse")
    @Operation(summary = "Parse resume and extract structured data")
    public Mono<ResponseEntity<ResumeData>> parseResume(
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.parseResume(file)
            .map(ResponseEntity::ok)
            .onErrorResume(error -> {
                log.error("Resume parsing error: {}", error.getMessage());
                return Mono.just(ResponseEntity.badRequest().build());
            });
    }
    
    @PostMapping("/resume/match")
    @Operation(summary = "Match resume against job requirements")
    public Mono<ResponseEntity<MatchResult>> matchResume(
            @RequestBody MatchRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.matchResumeToJob(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/email/compose")
    @Operation(summary = "Generate professional email")
    public Mono<ResponseEntity<EmailContent>> composeEmail(
            @Valid @RequestBody EmailCompositionRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.composeEmail(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/tasks/suggest")
    @Operation(summary = "Generate task suggestions based on context")
    public Mono<ResponseEntity<TaskSuggestions>> suggestTasks(
            @Valid @RequestBody TaskSuggestionRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.suggestTasks(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/review/assist")
    @Operation(summary = "Assist with performance review writing")
    public Mono<ResponseEntity<ReviewAssistance>> assistReview(
            @Valid @RequestBody ReviewAssistanceRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.assistWithReview(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/goals/generate")
    @Operation(summary = "Generate SMART goals for employee")
    public Mono<ResponseEntity<GoalSuggestions>> generateGoals(
            @Valid @RequestBody GoalGenerationRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.generateGoals(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/policy/query")
    @Operation(summary = "Query HR policies and get answers")
    public Mono<ResponseEntity<PolicyAnswer>> queryPolicy(
            @Valid @RequestBody PolicyQueryRequest request,
            @RequestHeader(value = "X-User-Id") String userId,
            @RequestHeader(value = "X-Tenant-Id") String tenantId) {
        
        return hrAssistantService.queryPolicy(request, tenantId)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/interview/questions")
    @Operation(summary = "Generate interview questions for a role")
    public Mono<ResponseEntity<InterviewQuestions>> generateInterviewQuestions(
            @Valid @RequestBody InterviewQuestionRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.generateInterviewQuestions(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/job-description/generate")
    @Operation(summary = "Generate job description")
    public Mono<ResponseEntity<JobDescription>> generateJobDescription(
            @Valid @RequestBody JobDescriptionRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.generateJobDescription(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/feedback/analyze")
    @Operation(summary = "Analyze feedback sentiment and themes")
    public Mono<ResponseEntity<FeedbackAnalysis>> analyzeFeedback(
            @Valid @RequestBody FeedbackAnalysisRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.analyzeFeedback(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/training/recommend")
    @Operation(summary = "Recommend training based on skills gap")
    public Mono<ResponseEntity<TrainingRecommendations>> recommendTraining(
            @Valid @RequestBody TrainingRecommendationRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.recommendTraining(request)
            .map(ResponseEntity::ok);
    }
    
    @PostMapping("/exit/analyze")
    @Operation(summary = "Analyze exit interview responses")
    public Mono<ResponseEntity<ExitAnalysis>> analyzeExitInterview(
            @Valid @RequestBody ExitInterviewRequest request,
            @RequestHeader(value = "X-User-Id") String userId) {
        
        return hrAssistantService.analyzeExitInterview(request)
            .map(ResponseEntity::ok);
    }
}