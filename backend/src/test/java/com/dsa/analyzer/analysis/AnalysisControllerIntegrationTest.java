package com.dsa.analyzer.analysis;

import com.dsa.analyzer.execution.ExecutionStatus;
import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.submission.Submission;
import com.dsa.analyzer.submission.SubmissionRepository;
import com.dsa.analyzer.testcase.TestCase;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AnalysisControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AnalysisRateLimiter rateLimiter;

    @Autowired
    private JwtService jwtService;

    private User owner;
    private User otherUser;
    private String ownerToken;
    private String otherToken;
    private Submission submission;

    @BeforeEach
    void setUp() {
        rateLimiter.reset();

        owner = User.builder()
                .name("Student One")
                .email("student1_ai@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(owner);
        ownerToken = jwtService.generateToken(UserPrincipal.create(owner));

        otherUser = User.builder()
                .name("Student Two")
                .email("student2_ai@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(otherUser);
        otherToken = jwtService.generateToken(UserPrincipal.create(otherUser));

        TestCase tc = TestCase.builder()
                .input("5")
                .expectedOutput("10")
                .isSample(true)
                .isHidden(false)
                .orderIndex(1)
                .build();

        Problem problem = Problem.builder()
                .title("Double Number")
                .slug("double-number-ai-test")
                .description("Given n, return 2*n.")
                .difficulty(Difficulty.EASY)
                .build();
        problem.addTestCase(tc);
        problemRepository.save(problem);

        submission = Submission.builder()
                .user(owner)
                .problem(problem)
                .language("CPP")
                .sourceCode("int main() { cout << 5; }")
                .status(ExecutionStatus.WRONG_ANSWER)
                .passedTestCases(0)
                .totalTestCases(1)
                .build();
        submissionRepository.save(submission);
    }

    @Test
    void analyze_withoutAuth_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/v1/submissions/" + submission.getId() + "/analyze"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void analyze_asOtherUser_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/v1/submissions/" + submission.getId() + "/analyze")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void analyze_asOwner_shouldGenerateAndCacheAnalysis() throws Exception {
        // First call: generates analysis
        String responseContent = mockMvc.perform(post("/api/v1/submissions/" + submission.getId() + "/analyze")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.submissionId").value(submission.getId()))
                .andExpect(jsonPath("$.data.mistakeSummary").isNotEmpty())
                .andExpect(jsonPath("$.data.explanation").isNotEmpty())
                .andExpect(jsonPath("$.data.correctedCode").isNotEmpty())
                .andExpect(jsonPath("$.data.timeComplexity").isNotEmpty())
                .andExpect(jsonPath("$.data.hints").isArray())
                .andReturn().getResponse().getContentAsString();

        long firstAnalysisId = objectMapper.readTree(responseContent).get("data").get("id").asLong();

        // Second call: should return the exact cached analysis (same ID)
        mockMvc.perform(post("/api/v1/submissions/" + submission.getId() + "/analyze")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(firstAnalysisId));

        // GET endpoint retrieves cached analysis
        mockMvc.perform(get("/api/v1/submissions/" + submission.getId() + "/analysis")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(firstAnalysisId));
    }

    @Test
    void getAnalysis_beforeGenerated_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/submissions/" + submission.getId() + "/analysis")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isNotFound());
    }
}
