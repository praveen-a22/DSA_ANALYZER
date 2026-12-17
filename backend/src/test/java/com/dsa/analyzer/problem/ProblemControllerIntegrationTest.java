package com.dsa.analyzer.problem;

import com.dsa.analyzer.problem.dto.CreateProblemRequest;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.testcase.TestCase;
import com.dsa.analyzer.testcase.dto.CreateTestCaseRequest;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProblemControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String userToken;
    private String adminToken;
    private Problem savedProblem;

    @BeforeEach
    void setUp() {
        // Create test user
        User regularUser = User.builder()
                .name("Normal User")
                .email("user_test@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(regularUser);
        userToken = jwtService.generateToken(UserPrincipal.create(regularUser));

        // Create test admin
        User adminUser = User.builder()
                .name("Admin User")
                .email("admin_test@example.com")
                .passwordHash("password")
                .role(Role.ROLE_ADMIN)
                .build();
        userRepository.save(adminUser);
        adminToken = jwtService.generateToken(UserPrincipal.create(adminUser));

        // Create sample problem with 1 sample testcase and 1 hidden testcase
        Problem problem = Problem.builder()
                .title("Reverse String")
                .slug("reverse-string")
                .description("Write a function that reverses a string.")
                .difficulty(Difficulty.EASY)
                .tags("String, Two Pointers")
                .constraints("1 <= s.length <= 10^5")
                .timeLimitMs(2000)
                .memoryLimitKb(262144)
                .build();

        TestCase sampleTc = TestCase.builder()
                .input("hello")
                .expectedOutput("olleh")
                .isSample(true)
                .isHidden(false)
                .orderIndex(1)
                .build();

        TestCase hiddenTc = TestCase.builder()
                .input("racecar")
                .expectedOutput("racecar")
                .isSample(false)
                .isHidden(true)
                .orderIndex(2)
                .build();

        problem.addTestCase(sampleTc);
        problem.addTestCase(hiddenTc);
        savedProblem = problemRepository.save(problem);
    }

    @Test
    void getProblems_shouldReturnPublicPaginatedList() throws Exception {
        mockMvc.perform(get("/api/v1/problems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
    }

    @Test
    void getProblems_withDifficultyFilter_shouldReturnMatchingProblems() throws Exception {
        mockMvc.perform(get("/api/v1/problems")
                        .param("difficulty", "EASY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].difficulty").value("EASY"));
    }

    @Test
    void getProblem_asNormalUser_shouldHideHiddenTestCases() throws Exception {
        mockMvc.perform(get("/api/v1/problems/{idOrSlug}", savedProblem.getSlug()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Reverse String"))
                .andExpect(jsonPath("$.data.totalTestCasesCount").value(2))
                .andExpect(jsonPath("$.data.testCases", hasSize(1))) // only sample case visible
                .andExpect(jsonPath("$.data.testCases[0].sample").value(true));
    }

    @Test
    void getProblem_asAdmin_shouldShowAllTestCases() throws Exception {
        mockMvc.perform(get("/api/v1/problems/{idOrSlug}", savedProblem.getSlug())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalTestCasesCount").value(2))
                .andExpect(jsonPath("$.data.testCases", hasSize(2))); // admin sees all cases
    }

    @Test
    void createProblem_withoutToken_shouldReturn401() throws Exception {
        CreateProblemRequest request = new CreateProblemRequest(
                "Palindrome Number", "palindrome-number", "Check if number is palindrome",
                Difficulty.EASY, "Math", "x >= 0", 2000, 262144, List.of()
        );

        mockMvc.perform(post("/api/v1/problems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createProblem_asRegularUser_shouldReturn403() throws Exception {
        CreateProblemRequest request = new CreateProblemRequest(
                "Palindrome Number", "palindrome-number", "Check if number is palindrome",
                Difficulty.EASY, "Math", "x >= 0", 2000, 262144, List.of()
        );

        mockMvc.perform(post("/api/v1/problems")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createProblem_asAdmin_shouldSucceed() throws Exception {
        CreateTestCaseRequest sampleTc = new CreateTestCaseRequest("121", "true", true, false, 1);
        CreateTestCaseRequest hiddenTc = new CreateTestCaseRequest("-121", "false", false, true, 2);

        CreateProblemRequest request = new CreateProblemRequest(
                "Palindrome Number", "palindrome-number", "Check if number is palindrome",
                Difficulty.EASY, "Math", "x >= 0", 2000, 262144, List.of(sampleTc, hiddenTc)
        );

        mockMvc.perform(post("/api/v1/problems")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.slug").value("palindrome-number"))
                .andExpect(jsonPath("$.data.totalTestCasesCount").value(2));
    }
}
