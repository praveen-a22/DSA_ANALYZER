package com.dsa.analyzer.submission;

import com.dsa.analyzer.common.exception.BadRequestException;
import com.dsa.analyzer.common.exception.ResourceNotFoundException;
import com.dsa.analyzer.execution.ExecutionService;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.submission.dto.CreateSubmissionRequest;
import com.dsa.analyzer.submission.dto.SubmissionResponse;
import com.dsa.analyzer.submission.dto.SubmissionResultResponse;
import com.dsa.analyzer.submission.dto.SubmissionSummaryResponse;
import com.dsa.analyzer.testcase.TestCase;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import org.slf4j.Logger;
import com.dsa.analyzer.analysis.AiAnalysis;
import com.dsa.analyzer.analysis.dto.AiAnalysisResponse;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Service
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);

    private final SubmissionRepository submissionRepository;
    private final SubmissionResultRepository submissionResultRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final ExecutionService executionService;
    private final SubmissionRateLimiter rateLimiter;
    private final ExecutorService testCaseExecutor;
    private final ObjectMapper objectMapper;

    public SubmissionService(SubmissionRepository submissionRepository,
                             SubmissionResultRepository submissionResultRepository,
                             ProblemRepository problemRepository,
                             UserRepository userRepository,
                             ExecutionService executionService,
                             SubmissionRateLimiter rateLimiter,
                             @Qualifier("testCaseExecutor") ExecutorService testCaseExecutor,
                             ObjectMapper objectMapper) {
        this.submissionRepository = submissionRepository;
        this.submissionResultRepository = submissionResultRepository;
        this.problemRepository = problemRepository;
        this.userRepository = userRepository;
        this.executionService = executionService;
        this.rateLimiter = rateLimiter;
        this.testCaseExecutor = testCaseExecutor;
        this.objectMapper = objectMapper;
    }

    /**
     * Submits code for testing against all problem test cases.
     * Enforces rate limiting, runs test cases concurrently with early compilation short-circuiting,
     * and persists overall and per-test-case results.
     */
    @Transactional
    public SubmissionResponse submit(CreateSubmissionRequest request, Long userId) {
        // 1. Enforce rate limiting: 10/min per user
        rateLimiter.checkRateLimit(userId);

        // 2. Validate User & Problem
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + request.getProblemId()));

        List<TestCase> testCases = problem.getTestCases();
        if (testCases == null || testCases.isEmpty()) {
            throw new BadRequestException("Problem has no test cases configured for execution");
        }

        // Sort test cases by orderIndex
        List<TestCase> sortedCases = new ArrayList<>(testCases);
        sortedCases.sort(Comparator.comparingInt(TestCase::getOrderIndex));

        int totalCases = sortedCases.size();
        double timeLimitSec = (double) problem.getTimeLimitMs() / 1000.0;
        int memoryLimitKb = problem.getMemoryLimitKb();
        String language = request.getLanguage() != null ? request.getLanguage().trim().toUpperCase() : "CPP";

        log.info("Processing submission for user {} on problem {} with {} test cases", userId, problem.getId(), totalCases);

        // 3. Run First Test Case to short-circuit if Compilation Error occurs
        TestCase firstCase = sortedCases.get(0);
        ExecutionRequest firstReq = new ExecutionRequest(
                language,
                request.getSourceCode(),
                firstCase.getInput(),
                firstCase.getExpectedOutput(),
                timeLimitSec,
                memoryLimitKb
        );
        ExecutionResult firstResult = executionService.execute(firstReq);

        List<ExecutionResult> allResults = new ArrayList<>(Collections.nCopies(totalCases, null));
        allResults.set(0, firstResult);

        ExecutionStatus overallStatus;
        String compileOutput = null;
        int passedCount = 0;
        int maxTime = firstResult.getTimeMs() != null ? firstResult.getTimeMs() : 0;
        int maxMemory = firstResult.getMemoryKb() != null ? firstResult.getMemoryKb() : 0;

        // If first case produced compilation error, stop early and skip remaining cases
        if (firstResult.getStatus() == ExecutionStatus.COMPILATION_ERROR) {
            log.info("Compilation error detected on first test case for submission by user {}. Aborting remaining test cases.", userId);
            overallStatus = ExecutionStatus.COMPILATION_ERROR;
            compileOutput = firstResult.getCompileOutput();
        } else {
            // 4. Run remaining test cases concurrently with bounded thread pool
            if (totalCases > 1) {
                List<CompletableFuture<Void>> futures = new ArrayList<>();
                for (int i = 1; i < totalCases; i++) {
                    final int index = i;
                    final TestCase tc = sortedCases.get(index);
                    CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                        ExecutionRequest req = new ExecutionRequest(
                                language,
                                request.getSourceCode(),
                                tc.getInput(),
                                tc.getExpectedOutput(),
                                timeLimitSec,
                                memoryLimitKb
                        );
                        ExecutionResult res = executionService.execute(req);
                        allResults.set(index, res);
                    }, testCaseExecutor);
                    futures.add(future);
                }

                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            }

            // 5. Aggregate metrics and determine overall status
            overallStatus = ExecutionStatus.ACCEPTED;
            for (int i = 0; i < totalCases; i++) {
                ExecutionResult res = allResults.get(i);
                if (res != null) {
                    if (res.isPassed()) {
                        passedCount++;
                    } else if (overallStatus == ExecutionStatus.ACCEPTED) {
                        // First failing verdict determines overall status
                        overallStatus = res.getStatus();
                    }

                    if (res.getStatus() == ExecutionStatus.COMPILATION_ERROR) {
                        overallStatus = ExecutionStatus.COMPILATION_ERROR;
                        compileOutput = res.getCompileOutput();
                    }

                    if (res.getTimeMs() != null && res.getTimeMs() > maxTime) {
                        maxTime = res.getTimeMs();
                    }
                    if (res.getMemoryKb() != null && res.getMemoryKb() > maxMemory) {
                        maxMemory = res.getMemoryKb();
                    }
                }
            }
        }

        // 6. Build and save Submission entity
        Submission submission = Submission.builder()
                .user(user)
                .problem(problem)
                .language(language)
                .sourceCode(request.getSourceCode())
                .status(overallStatus)
                .executionTimeMs(maxTime)
                .memoryUsedKb(maxMemory)
                .passedTestCases(passedCount)
                .totalTestCases(totalCases)
                .compileOutput(compileOutput)
                .build();

        Submission savedSubmission = submissionRepository.save(submission);

        // 7. Build and save per-test-case SubmissionResult records
        List<SubmissionResult> savedResults = new ArrayList<>();
        int countToSave = (overallStatus == ExecutionStatus.COMPILATION_ERROR) ? 1 : totalCases;
        for (int i = 0; i < countToSave; i++) {
            TestCase tc = sortedCases.get(i);
            ExecutionResult res = allResults.get(i);

            SubmissionResult sr = SubmissionResult.builder()
                    .submission(savedSubmission)
                    .testCase(tc)
                    .status(res != null ? res.getStatus() : ExecutionStatus.INTERNAL_ERROR)
                    .executionTimeMs(res != null ? res.getTimeMs() : null)
                    .memoryUsedKb(res != null ? res.getMemoryKb() : null)
                    .stdout(res != null ? res.getStdout() : null)
                    .stderr(res != null ? res.getStderr() : null)
                    .passed(res != null && res.isPassed())
                    .orderIndex(tc.getOrderIndex())
                    .build();

            savedResults.add(submissionResultRepository.save(sr));
        }

        savedSubmission.setResults(savedResults);

        boolean isAdmin = user.getRole() == Role.ROLE_ADMIN;
        return mapToResponse(savedSubmission, isAdmin);
    }

    /**
     * Retrieves paginated submission history for a specific user.
     */
    @Transactional(readOnly = true)
    public Page<SubmissionSummaryResponse> getSubmissionsForUser(Long userId, Pageable pageable) {
        return getSubmissionsForUser(userId, null, null, null, null, pageable);
    }

    /**
     * Retrieves filtered and paginated submission history for a specific user.
     */
    @Transactional(readOnly = true)
    public Page<SubmissionSummaryResponse> getSubmissionsForUser(
            Long userId,
            Long problemId,
            ExecutionStatus status,
            Instant dateFrom,
            Instant dateTo,
            Pageable pageable) {
        return submissionRepository.findFilteredSubmissions(userId, problemId, status, dateFrom, dateTo, pageable)
                .map(this::mapToSummaryResponse);
    }

    /**
     * Retrieves a submission by ID with ownership check (uses entity graph to prevent N+1 queries).
     */
    @Transactional(readOnly = true)
    public SubmissionResponse getSubmissionById(Long submissionId, Long currentUserId, boolean isAdmin) {
        Submission submission = submissionRepository.findWithDetailsById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found with id: " + submissionId));

        if (!submission.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to view this submission");
        }

        return mapToResponse(submission, isAdmin);
    }

    /**
     * Maps a Submission to a SubmissionResponse with data masking rules:
     * - Hidden test cases only show pass/fail, status, time, memory (input/expected/actual masked as null).
     * - Sample cases show full input, expected, and actual.
     * - The first failing visible case shows input, expected, and actual.
     * - Admins see everything unmasked.
     */
    private SubmissionResponse mapToResponse(Submission s, boolean isAdmin) {
        List<SubmissionResultResponse> resultResponses = new ArrayList<>();

        boolean foundFirstFailingVisibleCase = false;

        for (SubmissionResult r : s.getResults()) {
            TestCase tc = r.getTestCase();
            boolean isSample = tc != null && tc.isSample();
            boolean isHidden = tc != null && tc.isHidden();

            boolean revealDetails = isAdmin;
            if (!isAdmin) {
                if (isSample) {
                    revealDetails = true;
                } else if (!isHidden && !r.isPassed() && !foundFirstFailingVisibleCase) {
                    // Show details for the first failing visible case
                    revealDetails = true;
                    foundFirstFailingVisibleCase = true;
                }
            }

            SubmissionResultResponse dto = SubmissionResultResponse.builder()
                    .id(r.getId())
                    .testCaseId(tc != null ? tc.getId() : null)
                    .orderIndex(r.getOrderIndex())
                    .status(r.getStatus())
                    .passed(r.isPassed())
                    .executionTimeMs(r.getExecutionTimeMs())
                    .memoryUsedKb(r.getMemoryUsedKb())
                    .isSample(isSample)
                    .isHidden(isHidden)
                    .input(revealDetails && tc != null ? tc.getInput() : null)
                    .expectedOutput(revealDetails && tc != null ? tc.getExpectedOutput() : null)
                    .actualOutput(revealDetails ? r.getStdout() : null)
                    .stderr(revealDetails ? r.getStderr() : null)
                    .build();

            resultResponses.add(dto);
        }

        boolean hasAi = s.getAiAnalysis() != null;
        AiAnalysisResponse aiResponse = hasAi ? mapAiAnalysisToResponse(s.getAiAnalysis()) : null;

        return SubmissionResponse.builder()
                .id(s.getId())
                .problemId(s.getProblem().getId())
                .problemTitle(s.getProblem().getTitle())
                .problemSlug(s.getProblem().getSlug())
                .language(s.getLanguage())
                .sourceCode(s.getSourceCode())
                .status(s.getStatus())
                .executionTimeMs(s.getExecutionTimeMs())
                .memoryUsedKb(s.getMemoryUsedKb())
                .passedTestCases(s.getPassedTestCases())
                .totalTestCases(s.getTotalTestCases())
                .compileOutput(s.getCompileOutput())
                .createdAt(s.getCreatedAt())
                .hasAnalysis(hasAi)
                .analysis(aiResponse)
                .results(resultResponses)
                .build();
    }

    private SubmissionSummaryResponse mapToSummaryResponse(Submission s) {
        return SubmissionSummaryResponse.builder()
                .id(s.getId())
                .problemId(s.getProblem().getId())
                .problemTitle(s.getProblem().getTitle())
                .problemSlug(s.getProblem().getSlug())
                .language(s.getLanguage())
                .status(s.getStatus())
                .executionTimeMs(s.getExecutionTimeMs())
                .memoryUsedKb(s.getMemoryUsedKb())
                .passedTestCases(s.getPassedTestCases())
                .totalTestCases(s.getTotalTestCases())
                .createdAt(s.getCreatedAt())
                .hasAnalysis(s.getAiAnalysis() != null)
                .build();
    }

    private AiAnalysisResponse mapAiAnalysisToResponse(AiAnalysis a) {
        if (a == null) {
            return null;
        }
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
                .submissionId(a.getSubmission() != null ? a.getSubmission().getId() : null)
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
