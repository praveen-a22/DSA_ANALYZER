package com.dsa.analyzer.submission;

import com.dsa.analyzer.execution.ExecutionService;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.execution.dto.ExecutionResult;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.submission.dto.CreateSubmissionRequest;
import com.dsa.analyzer.submission.dto.SubmissionResponse;
import com.dsa.analyzer.testcase.TestCase;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceUnitTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private SubmissionResultRepository submissionResultRepository;

    @Mock
    private ProblemRepository problemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ExecutionService executionService;

    @Mock
    private SubmissionRateLimiter rateLimiter;

    private ExecutorService testCaseExecutor;
    private ObjectMapper objectMapper;
    private SubmissionService submissionService;

    @BeforeEach
    void setUp() {
        testCaseExecutor = Executors.newFixedThreadPool(4);
        objectMapper = new ObjectMapper();
        lenient().when(submissionResultRepository.save(any(SubmissionResult.class))).thenAnswer(inv -> inv.getArgument(0));
        submissionService = new SubmissionService(
                submissionRepository,
                submissionResultRepository,
                problemRepository,
                userRepository,
                executionService,
                rateLimiter,
                testCaseExecutor,
                objectMapper
        );
    }

    @Test
    void shouldShortCircuitOnCompilationError() {
        Long userId = 1L;
        Long problemId = 10L;

        User user = User.builder().id(userId).email("user@test.com").name("Test User").role(Role.ROLE_USER).build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        TestCase tc1 = TestCase.builder().id(101L).input("1 2").expectedOutput("3").isSample(true).isHidden(false).orderIndex(1).build();
        TestCase tc2 = TestCase.builder().id(102L).input("5 5").expectedOutput("10").isSample(false).isHidden(true).orderIndex(2).build();
        List<TestCase> testCases = List.of(tc1, tc2);

        Problem problem = Problem.builder().id(problemId).title("Add Two Numbers").slug("add-two-numbers")
                .timeLimitMs(1000).memoryLimitKb(262144).testCases(testCases).build();
        when(problemRepository.findById(problemId)).thenReturn(Optional.of(problem));

        // Compile error result
        ExecutionResult compileErrorResult = ExecutionResult.builder()
                .status(ExecutionStatus.COMPILATION_ERROR)
                .compileOutput("error: expected ';' before '}' token")
                .timeMs(0)
                .memoryKb(0)
                .build();
        when(executionService.execute(any())).thenReturn(compileErrorResult);

        when(submissionRepository.save(any(Submission.class))).thenAnswer(invocation -> {
            Submission s = invocation.getArgument(0);
            s.setId(999L);
            return s;
        });

        CreateSubmissionRequest req = new CreateSubmissionRequest(problemId, "CPP", "int main() { invalid syntax }");
        SubmissionResponse response = submissionService.submit(req, userId);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(ExecutionStatus.COMPILATION_ERROR);
        assertThat(response.getCompileOutput()).contains("expected ';'");
        // Only 1 execution was executed because it short-circuited
        verify(executionService, times(1)).execute(any());
        verify(submissionResultRepository, times(1)).save(any());
    }

    @Test
    void shouldExecuteAllTestCasesAndReportAccepted() {
        Long userId = 1L;
        Long problemId = 10L;

        User user = User.builder().id(userId).email("user@test.com").name("Test User").role(Role.ROLE_USER).build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        TestCase tc1 = TestCase.builder().id(101L).input("1 2").expectedOutput("3").isSample(true).isHidden(false).orderIndex(1).build();
        TestCase tc2 = TestCase.builder().id(102L).input("2 3").expectedOutput("5").isSample(false).isHidden(true).orderIndex(2).build();

        Problem problem = Problem.builder().id(problemId).title("Add Two Numbers").slug("add-two-numbers")
                .timeLimitMs(1000).memoryLimitKb(262144).testCases(List.of(tc1, tc2)).build();
        when(problemRepository.findById(problemId)).thenReturn(Optional.of(problem));

        ExecutionResult passedResult = ExecutionResult.builder()
                .status(ExecutionStatus.ACCEPTED)
                .passed(true)
                .stdout("3\n")
                .timeMs(15)
                .memoryKb(2048)
                .build();
        when(executionService.execute(any())).thenReturn(passedResult);

        when(submissionRepository.save(any(Submission.class))).thenAnswer(inv -> {
            Submission s = inv.getArgument(0);
            s.setId(500L);
            return s;
        });

        CreateSubmissionRequest req = new CreateSubmissionRequest(problemId, "CPP", "int main() { return 0; }");
        SubmissionResponse response = submissionService.submit(req, userId);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(ExecutionStatus.ACCEPTED);
        assertThat(response.getPassedTestCases()).isEqualTo(2);
        assertThat(response.getTotalTestCases()).isEqualTo(2);
        verify(executionService, times(2)).execute(any());
    }

    @Test
    void shouldDenyAccessWhenNonOwnerAndNonAdminRetrievesSubmission() {
        Long ownerId = 1L;
        Long otherUserId = 2L;

        User owner = User.builder().id(ownerId).email("owner@test.com").build();
        Problem problem = Problem.builder().id(10L).title("Test").slug("test").build();

        Submission submission = Submission.builder()
                .id(100L)
                .user(owner)
                .problem(problem)
                .results(new ArrayList<>())
                .build();
        when(submissionRepository.findWithDetailsById(100L)).thenReturn(Optional.of(submission));

        // other user (not admin) accesses -> AccessDeniedException
        assertThatThrownBy(() -> submissionService.getSubmissionById(100L, otherUserId, false))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("permission");
    }

    @Test
    void shouldMaskHiddenTestCaseDetailsForNonAdmin() {
        Long userId = 1L;
        User user = User.builder().id(userId).email("user@test.com").build();
        Problem problem = Problem.builder().id(10L).title("Test").slug("test").build();

        TestCase sampleTc = TestCase.builder().id(1L).isSample(true).isHidden(false).input("sample-in").expectedOutput("sample-out").build();
        TestCase hiddenTc = TestCase.builder().id(2L).isSample(false).isHidden(true).input("secret-in").expectedOutput("secret-out").build();

        SubmissionResult sampleRes = SubmissionResult.builder().id(11L).testCase(sampleTc).status(ExecutionStatus.ACCEPTED).passed(true).stdout("sample-out").build();
        SubmissionResult hiddenRes = SubmissionResult.builder().id(12L).testCase(hiddenTc).status(ExecutionStatus.ACCEPTED).passed(true).stdout("secret-out").build();

        Submission submission = Submission.builder()
                .id(100L)
                .user(user)
                .problem(problem)
                .results(List.of(sampleRes, hiddenRes))
                .build();
        when(submissionRepository.findWithDetailsById(100L)).thenReturn(Optional.of(submission));

        SubmissionResponse res = submissionService.getSubmissionById(100L, userId, false);

        assertThat(res.getResults()).hasSize(2);
        // Sample test case input/output visible
        assertThat(res.getResults().get(0).getInput()).isEqualTo("sample-in");
        assertThat(res.getResults().get(0).getExpectedOutput()).isEqualTo("sample-out");
        // Hidden test case masked for non-admin
        assertThat(res.getResults().get(1).getInput()).isNull();
        assertThat(res.getResults().get(1).getExpectedOutput()).isNull();
        assertThat(res.getResults().get(1).getActualOutput()).isNull();
    }
}
