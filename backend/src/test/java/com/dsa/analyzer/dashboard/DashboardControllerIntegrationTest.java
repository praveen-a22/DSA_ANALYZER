package com.dsa.analyzer.dashboard;

import com.dsa.analyzer.analysis.AiAnalysis;
import com.dsa.analyzer.analysis.AiAnalysisRepository;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.submission.Submission;
import com.dsa.analyzer.submission.SubmissionRepository;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DashboardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AiAnalysisRepository aiAnalysisRepository;

    @Autowired
    private JwtService jwtService;

    private User user;
    private String token;
    private Problem prob1;
    private Problem prob2;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .name("Dashboard Tester")
                .email("dashboard_test@example.com")
                .passwordHash("hashedpass")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user);
        token = jwtService.generateToken(UserPrincipal.create(user));

        prob1 = Problem.builder()
                .title("Two Sum Test")
                .slug("two-sum-test")
                .description("Two sum description")
                .difficulty(Difficulty.EASY)
                .tags("Array, Hash Table")
                .build();
        problemRepository.save(prob1);

        prob2 = Problem.builder()
                .title("Max Subarray Test")
                .slug("max-subarray-test")
                .description("Max subarray description")
                .difficulty(Difficulty.MEDIUM)
                .tags("Array, Dynamic Programming")
                .build();
        problemRepository.save(prob2);
    }

    @Test
    void getDashboardStats_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getDashboardStats_newUser_shouldReturnZeroesAndSuggestedProblem() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalSubmissions").value(0))
                .andExpect(jsonPath("$.data.problemsSolved").value(0))
                .andExpect(jsonPath("$.data.acceptanceRate").value(0.0))
                .andExpect(jsonPath("$.data.currentStreak").value(0))
                .andExpect(jsonPath("$.data.longestStreak").value(0))
                .andExpect(jsonPath("$.data.submissionsPerDay", hasSize(30)))
                .andExpect(jsonPath("$.data.recentActivity", hasSize(0)))
                .andExpect(jsonPath("$.data.suggestedProblem.title").value("Two Sum Test"));
    }

    @Test
    void getDashboardStats_activeUser_shouldCalculateMetricsStreaksAndBreakdowns() throws Exception {
        // Sub 1: Today, Accepted on prob1
        Submission sub1 = Submission.builder()
                .user(user)
                .problem(prob1)
                .language("CPP")
                .sourceCode("code1")
                .status(ExecutionStatus.ACCEPTED)
                .passedTestCases(5)
                .totalTestCases(5)
                .build();
        submissionRepository.save(sub1);

        // Sub 2: Yesterday, Wrong Answer on prob1 with AI analysis
        Submission sub2 = Submission.builder()
                .user(user)
                .problem(prob1)
                .language("CPP")
                .sourceCode("code2")
                .status(ExecutionStatus.WRONG_ANSWER)
                .passedTestCases(2)
                .totalTestCases(5)
                .build();
        submissionRepository.save(sub2);
        sub2.setCreatedAt(Instant.now().minus(1, ChronoUnit.DAYS));

        AiAnalysis analysis = AiAnalysis.builder()
                .submission(sub2)
                .mistakeSummary("Off-by-one boundary check")
                .explanation("Loop index exceeded boundary")
                .modelUsed("gpt-4o-mini")
                .build();
        aiAnalysisRepository.save(analysis);
        sub2.setAiAnalysis(analysis);

        // Sub 3: 2 Days ago, Compilation Error on prob2
        Submission sub3 = Submission.builder()
                .user(user)
                .problem(prob2)
                .language("CPP")
                .sourceCode("code3")
                .status(ExecutionStatus.COMPILATION_ERROR)
                .passedTestCases(0)
                .totalTestCases(3)
                .build();
        submissionRepository.save(sub3);
        sub3.setCreatedAt(Instant.now().minus(2, ChronoUnit.DAYS));

        mockMvc.perform(get("/api/v1/dashboard/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalSubmissions").value(3))
                .andExpect(jsonPath("$.data.problemsSolved").value(1))
                .andExpect(jsonPath("$.data.acceptanceRate").value(33.3))
                .andExpect(jsonPath("$.data.currentStreak").value(1))
                .andExpect(jsonPath("$.data.longestStreak").value(1))
                .andExpect(jsonPath("$.data.recentActivity", hasSize(3)))
                .andExpect(jsonPath("$.data.commonMistakes", hasSize(1)))
                .andExpect(jsonPath("$.data.commonMistakes[0].mistake").value("Off-by-one boundary check"))
                .andExpect(jsonPath("$.data.commonMistakes[0].count").value(1))
                .andExpect(jsonPath("$.data.suggestedProblem.title").value("Max Subarray Test"))
                .andExpect(jsonPath("$.data.solvedByDifficulty", notNullValue()))
                .andExpect(jsonPath("$.data.solvedByTag", notNullValue()));
    }
}
