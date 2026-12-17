package com.dsa.analyzer.execution;

import com.dsa.analyzer.execution.dto.ExecutionRequest;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ExecutionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() {
        User admin = User.builder()
                .name("Execution Admin")
                .email("exec_admin@example.com")
                .passwordHash("password")
                .role(Role.ROLE_ADMIN)
                .build();
        userRepository.save(admin);
        adminToken = jwtService.generateToken(UserPrincipal.create(admin));

        User user = User.builder()
                .name("Normal User")
                .email("exec_user@example.com")
                .passwordHash("password")
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user);
        userToken = jwtService.generateToken(UserPrincipal.create(user));
    }

    @Test
    void runCode_asAdmin_shouldReturn200() throws Exception {
        ExecutionRequest request = new ExecutionRequest(
                "CPP",
                "#include <iostream>\nint main() { std::cout << \"Hello World\"; return 0; }",
                "",
                "Hello World",
                2.0,
                262144
        );

        mockMvc.perform(post("/api/v1/execution/run")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.data.passed").value(true));
    }

    @Test
    void runCode_withoutToken_shouldReturn401() throws Exception {
        ExecutionRequest request = new ExecutionRequest(
                "CPP", "int main() { return 0; }", "", "", 2.0, 262144
        );

        mockMvc.perform(post("/api/v1/execution/run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void runCode_asRegularUser_shouldReturn403() throws Exception {
        ExecutionRequest request = new ExecutionRequest(
                "CPP", "int main() { return 0; }", "", "", 2.0, 262144
        );

        mockMvc.perform(post("/api/v1/execution/run")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
