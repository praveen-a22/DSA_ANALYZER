package com.dsa.analyzer.analysis;

import com.dsa.analyzer.analysis.dto.AiAnalysisResponse;
import com.dsa.analyzer.analysis.dto.AnalysisParsedResult;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.submission.Submission;
import com.dsa.analyzer.submission.SubmissionRepository;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalysisServiceUnitTest {

    @Mock
    private AiAnalysisRepository aiAnalysisRepository;

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private OpenRouterClient openRouterClient;

    @Mock
    private PromptBuilder promptBuilder;

    @Mock
    private AnalysisRateLimiter rateLimiter;

    private ObjectMapper objectMapper;
    private AnalysisService analysisService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        analysisService = new AnalysisService(
                aiAnalysisRepository,
                submissionRepository,
                openRouterClient,
                promptBuilder,
                rateLimiter,
                objectMapper
        );
    }

    @Test
    void shouldReturnCachedAnalysisWithoutCallingOpenRouter() {
        Long submissionId = 50L;
        Long userId = 1L;

        User user = User.builder().id(userId).email("user@test.com").role(Role.ROLE_USER).build();
        Problem problem = Problem.builder().id(10L).title("Two Sum").build();
        Submission submission = Submission.builder().id(submissionId).user(user).problem(problem).build();

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));

        AiAnalysis cached = AiAnalysis.builder()
                .id(99L)
                .submission(submission)
                .mistakeSummary("Off-by-one error")
                .explanation("The loop iterates one past the end")
                .failingReason("Array index out of bounds")
                .correctedCode("for (int i = 0; i < n; i++)")
                .optimizedApproach("Single pass hash map")
                .timeComplexity("O(n)")
                .spaceComplexity("O(n)")
                .hintsJson("[\"Check array bounds\"]")
                .build();
        when(aiAnalysisRepository.findBySubmissionId(submissionId)).thenReturn(Optional.of(cached));

        AiAnalysisResponse response = analysisService.analyzeSubmission(submissionId, userId, false);

        assertThat(response).isNotNull();
        assertThat(response.getMistakeSummary()).isEqualTo("Off-by-one error");
        assertThat(response.getTimeComplexity()).isEqualTo("O(n)");
        // Should not call rate limiter or openRouter
        verify(rateLimiter, never()).checkRateLimit(any());
        verify(openRouterClient, never()).analyze(any(), any(), anyBoolean());
    }

    @Test
    void shouldDenyAccessWhenUserDoesNotOwnSubmission() {
        Long submissionId = 50L;
        Long ownerId = 1L;
        Long unauthorizedUserId = 2L;

        User owner = User.builder().id(ownerId).build();
        Submission submission = Submission.builder().id(submissionId).user(owner).build();
        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));

        assertThatThrownBy(() -> analysisService.analyzeSubmission(submissionId, unauthorizedUserId, false))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");

        verify(openRouterClient, never()).analyze(any(), any(), anyBoolean());
    }

    @Test
    void shouldGenerateNewAnalysisWhenNotCached() {
        Long submissionId = 50L;
        Long userId = 1L;

        User user = User.builder().id(userId).email("user@test.com").build();
        Problem problem = Problem.builder().id(10L).title("Two Sum").build();
        Submission submission = Submission.builder()
                .id(submissionId)
                .user(user)
                .problem(problem)
                .status(ExecutionStatus.WRONG_ANSWER)
                .build();

        when(submissionRepository.findById(submissionId)).thenReturn(Optional.of(submission));
        when(aiAnalysisRepository.findBySubmissionId(submissionId)).thenReturn(Optional.empty());

        when(promptBuilder.buildSystemPrompt()).thenReturn("system-prompt");
        when(promptBuilder.buildUserPrompt(submission)).thenReturn("user-prompt");

        AnalysisParsedResult parsedResult = new AnalysisParsedResult(
                "Missing base case",
                "Recursion doesn't stop",
                "Stack overflow",
                "if (n <= 1) return n;",
                "Memoization",
                "O(n)",
                "O(n)",
                List.of("Add base condition")
        );
        when(openRouterClient.analyze(eq("system-prompt"), eq("user-prompt"), eq(false)))
                .thenReturn(parsedResult);
        when(openRouterClient.getModel()).thenReturn("google/gemini-flash");

        when(aiAnalysisRepository.save(any(AiAnalysis.class))).thenAnswer(inv -> {
            AiAnalysis a = inv.getArgument(0);
            a.setId(100L);
            return a;
        });

        AiAnalysisResponse response = analysisService.analyzeSubmission(submissionId, userId, false);

        assertThat(response).isNotNull();
        assertThat(response.getMistakeSummary()).isEqualTo("Missing base case");
        assertThat(response.getHints()).contains("Add base condition");
        verify(rateLimiter).checkRateLimit(userId);
        verify(aiAnalysisRepository).save(any(AiAnalysis.class));
    }
}
