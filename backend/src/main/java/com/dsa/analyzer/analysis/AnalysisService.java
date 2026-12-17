package com.dsa.analyzer.analysis;

import com.dsa.analyzer.analysis.dto.AiAnalysisResponse;
import com.dsa.analyzer.analysis.dto.AnalysisParsedResult;
import com.dsa.analyzer.common.exception.ResourceNotFoundException;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.submission.Submission;
import com.dsa.analyzer.submission.SubmissionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);

    private final AiAnalysisRepository aiAnalysisRepository;
    private final SubmissionRepository submissionRepository;
    private final OpenRouterClient openRouterClient;
    private final PromptBuilder promptBuilder;
    private final AnalysisRateLimiter rateLimiter;
    private final ObjectMapper objectMapper;

    public AnalysisService(AiAnalysisRepository aiAnalysisRepository,
                           SubmissionRepository submissionRepository,
                           OpenRouterClient openRouterClient,
                           PromptBuilder promptBuilder,
                           AnalysisRateLimiter rateLimiter,
                           ObjectMapper objectMapper) {
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.submissionRepository = submissionRepository;
        this.openRouterClient = openRouterClient;
        this.promptBuilder = promptBuilder;
        this.rateLimiter = rateLimiter;
        this.objectMapper = objectMapper;
    }

    /**
     * Generates or retrieves cached AI analysis for a submission.
     */
    @Transactional
    public AiAnalysisResponse analyzeSubmission(Long submissionId, Long currentUserId, boolean isAdmin) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionId));

        // Ownership check
        if (!submission.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to analyze this submission");
        }

        // Cache check: return existing analysis if already performed
        Optional<AiAnalysis> existing = aiAnalysisRepository.findBySubmissionId(submissionId);
        if (existing.isPresent()) {
            log.info("Returning cached AI analysis for submission id: {}", submissionId);
            return mapToResponse(existing.get());
        }

        // Enforce rate limit (5/min per user)
        rateLimiter.checkRateLimit(currentUserId);

        log.info("Generating new AI analysis for submission id: {}", submissionId);

        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildUserPrompt(submission);
        boolean isAccepted = submission.getStatus() == ExecutionStatus.ACCEPTED;

        AnalysisParsedResult parsed = openRouterClient.analyze(systemPrompt, userPrompt, isAccepted);

        String hintsJson = "[]";
        try {
            hintsJson = objectMapper.writeValueAsString(parsed.getHints());
        } catch (Exception ex) {
            log.error("Failed to serialize hints list to JSON: {}", ex.getMessage());
        }

        AiAnalysis analysis = AiAnalysis.builder()
                .submission(submission)
                .mistakeSummary(parsed.getMistakeSummary())
                .explanation(parsed.getExplanation())
                .failingReason(parsed.getFailingReason())
                .correctedCode(parsed.getCorrectedCode())
                .optimizedApproach(parsed.getOptimizedApproach())
                .timeComplexity(parsed.getTimeComplexity())
                .spaceComplexity(parsed.getSpaceComplexity())
                .hintsJson(hintsJson)
                .modelUsed(openRouterClient.getModel())
                .promptTokens(0)
                .completionTokens(0)
                .build();

        AiAnalysis saved = aiAnalysisRepository.save(analysis);
        submission.setAiAnalysis(saved);
        return mapToResponse(saved);
    }

    /**
     * Retrieves existing AI analysis for a submission.
     */
    @Transactional(readOnly = true)
    public AiAnalysisResponse getAnalysisBySubmissionId(Long submissionId, Long currentUserId, boolean isAdmin) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionId));

        if (!submission.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to view analysis for this submission");
        }

        AiAnalysis analysis = aiAnalysisRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("No AI analysis has been generated yet for submission id: " + submissionId));

        return mapToResponse(analysis);
    }

    private AiAnalysisResponse mapToResponse(AiAnalysis a) {
        List<String> hints = new ArrayList<>();
        if (a.getHintsJson() != null) {
            try {
                hints = objectMapper.readValue(a.getHintsJson(), new TypeReference<List<String>>() {});
            } catch (Exception ex) {
                log.warn("Failed to parse hints_json for analysis id {}: {}", a.getId(), ex.getMessage());
            }
        }

        return AiAnalysisResponse.builder()
                .id(a.getId())
                .submissionId(a.getSubmission().getId())
                .mistakeSummary(a.getMistakeSummary())
                .explanation(a.getExplanation())
                .failingReason(a.getFailingReason())
                .correctedCode(a.getCorrectedCode())
                .optimizedApproach(a.getOptimizedApproach())
                .timeComplexity(a.getTimeComplexity())
                .spaceComplexity(a.getSpaceComplexity())
                .hints(hints)
                .modelUsed(a.getModelUsed())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
