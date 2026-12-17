package com.dsa.analyzer.submission;

import com.dsa.analyzer.analysis.AiAnalysis;
import com.dsa.analyzer.analysis.AiAnalysisRepository;
import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SubmissionFilterIntegrationTest {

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
                .name("Filter Tester")
                .email("filter_tester@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user);
        token = jwtService.generateToken(UserPrincipal.create(user));

        prob1 = Problem.builder()
                .title("Prob One")
                .slug("prob-one-filter")
                .description("Desc 1")
                .difficulty(Difficulty.EASY)
                .build();
        problemRepository.save(prob1);

        prob2 = Problem.builder()
                .title("Prob Two")
                .slug("prob-two-filter")
                .description("Desc 2")
                .difficulty(Difficulty.MEDIUM)
                .build();
        problemRepository.save(prob2);

        // Sub 1: Prob 1, ACCEPTED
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

        // Sub 2: Prob 1, WRONG_ANSWER with AI Analysis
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

        AiAnalysis analysis = AiAnalysis.builder()
                .submission(sub2)
                .mistakeSummary("Logic bug")
                .explanation("Wrong algorithm")
                .modelUsed("mock")
                .build();
        aiAnalysisRepository.save(analysis);
        sub2.setAiAnalysis(analysis);

        // Sub 3: Prob 2, COMPILATION_ERROR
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
    }

    @Test
    void getSubmissions_all_shouldReturnThreeSubmissions() throws Exception {
        mockMvc.perform(get("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(3)));
    }

    @Test
    void getSubmissions_filterByProblem_shouldReturnMatching() throws Exception {
        mockMvc.perform(get("/api/v1/submissions?problemId=" + prob1.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)));

        mockMvc.perform(get("/api/v1/submissions?problemId=" + prob2.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].problemTitle").value("Prob Two"));
    }

    @Test
    void getSubmissions_filterByStatus_shouldReturnMatching() throws Exception {
        mockMvc.perform(get("/api/v1/submissions?status=ACCEPTED")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].status").value("ACCEPTED"));
    }

    @Test
    void getSubmissions_shouldIdentifyHasAnalysisFlag() throws Exception {
        mockMvc.perform(get("/api/v1/submissions?status=WRONG_ANSWER")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].hasAnalysis").value(true));
    }

    @Test
    void getSubmissions_filterByDate_shouldReturnMatching() throws Exception {
        Instant past = Instant.now().minusSeconds(3600);
        Instant future = Instant.now().plusSeconds(3600);

        mockMvc.perform(get("/api/v1/submissions")
                        .param("dateFrom", past.toString())
                        .param("dateTo", future.toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(3)));

        Instant farFuture = Instant.now().plusSeconds(7200);
        mockMvc.perform(get("/api/v1/submissions")
                        .param("dateFrom", farFuture.toString())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));
    }
}
