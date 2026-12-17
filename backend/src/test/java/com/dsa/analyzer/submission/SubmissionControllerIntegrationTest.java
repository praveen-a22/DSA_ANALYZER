package com.dsa.analyzer.submission;

import com.dsa.analyzer.problem.Difficulty;
import com.dsa.analyzer.problem.Problem;
import com.dsa.analyzer.problem.ProblemRepository;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.submission.dto.CreateSubmissionRequest;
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

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SubmissionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private SubmissionRateLimiter rateLimiter;

    @Autowired
    private JwtService jwtService;

    private User user1;
    private User user2;
    private String token1;
    private String token2;
    private Problem problem;

    @BeforeEach
    void setUp() {
        rateLimiter.reset();

        user1 = User.builder()
                .name("Alice")
                .email("alice_sub@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user1);
        token1 = jwtService.generateToken(UserPrincipal.create(user1));

        user2 = User.builder()
                .name("Bob")
                .email("bob_sub@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user2);
        token2 = jwtService.generateToken(UserPrincipal.create(user2));

        TestCase tc1 = TestCase.builder()
                .input("2 3")
                .expectedOutput("5")
                .isSample(true)
                .isHidden(false)
                .orderIndex(1)
                .build();

        TestCase tc2 = TestCase.builder()
                .input("10 20")
                .expectedOutput("30")
                .isSample(false)
                .isHidden(true)
                .orderIndex(2)
                .build();

        problem = Problem.builder()
                .title("Add Two Numbers")
                .slug("add-two-numbers-sub-test")
                .description("Given two integers, return their sum.")
                .difficulty(Difficulty.EASY)
                .tags("math")
                .constraints("1 <= a, b <= 100")
                .timeLimitMs(2000)
                .memoryLimitKb(262144)
                .build();

        problem.addTestCase(tc1);
        problem.addTestCase(tc2);
        problemRepository.save(problem);
    }

    @Test
    void submit_unauthenticated_shouldReturn401() throws Exception {
        CreateSubmissionRequest request = new CreateSubmissionRequest(
                problem.getId(), "CPP", "int main() { return 0; }"
        );

        mockMvc.perform(post("/api/v1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void submit_validCode_shouldEvaluateAndMaskHiddenTestCases() throws Exception {
        String code = """
                #include <iostream>
                using namespace std;
                int main() {
                    int a, b;
                    if (cin >> a >> b) {
                        cout << (a + b) << endl;
                    }
                    return 0;
                }
                """;

        CreateSubmissionRequest request = new CreateSubmissionRequest(
                problem.getId(), "CPP", code
        );

        mockMvc.perform(post("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.data.passedTestCases").value(2))
                .andExpect(jsonPath("$.data.totalTestCases").value(2))
                .andExpect(jsonPath("$.data.results", hasSize(2)))
                // First testcase is sample: visible details
                .andExpect(jsonPath("$.data.results[0].sample").value(true))
                .andExpect(jsonPath("$.data.results[0].passed").value(true))
                .andExpect(jsonPath("$.data.results[0].input").value("2 3"))
                .andExpect(jsonPath("$.data.results[0].expectedOutput").value("5"))
                // Second testcase is hidden: masked details
                .andExpect(jsonPath("$.data.results[1].hidden").value(true))
                .andExpect(jsonPath("$.data.results[1].passed").value(true))
                .andExpect(jsonPath("$.data.results[1].input").value(nullValue()))
                .andExpect(jsonPath("$.data.results[1].expectedOutput").value(nullValue()));
    }

    @Test
    void submit_compilationError_shouldShortCircuit() throws Exception {
        String code = """
                #include <iostream>
                int main() {
                    syntax_error;
                    return 0;
                }
                """;

        CreateSubmissionRequest request = new CreateSubmissionRequest(
                problem.getId(), "CPP", code
        );

        mockMvc.perform(post("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("COMPILATION_ERROR"))
                .andExpect(jsonPath("$.data.passedTestCases").value(0))
                .andExpect(jsonPath("$.data.compileOutput").isNotEmpty());
    }

    @Test
    void getSubmissions_shouldReturnOnlyOwnSubmissions() throws Exception {
        // User 1 submits
        CreateSubmissionRequest request = new CreateSubmissionRequest(
                problem.getId(), "CPP", "int main() { return 0; }"
        );
        mockMvc.perform(post("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // User 1 gets own submissions
        mockMvc.perform(get("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)));

        // User 2 has zero submissions
        mockMvc.perform(get("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));
    }

    @Test
    void getSubmissionById_otherUser_shouldReturn403() throws Exception {
        // User 1 creates submission
        CreateSubmissionRequest request = new CreateSubmissionRequest(
                problem.getId(), "CPP", "int main() { return 0; }"
        );
        String responseJson = mockMvc.perform(post("/api/v1/submissions")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long submissionId = objectMapper.readTree(responseJson).get("data").get("id").asLong();

        // User 1 can access
        mockMvc.perform(get("/api/v1/submissions/" + submissionId)
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(submissionId));

        // User 2 cannot access
        mockMvc.perform(get("/api/v1/submissions/" + submissionId)
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isForbidden());
    }
}
