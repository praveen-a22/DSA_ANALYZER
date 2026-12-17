package com.dsa.analyzer.auth;

import com.dsa.analyzer.auth.dto.AuthResponse;
import com.dsa.analyzer.auth.dto.LoginRequest;
import com.dsa.analyzer.auth.dto.RegisterRequest;
import com.dsa.analyzer.auth.dto.UserResponse;
import com.dsa.analyzer.common.exception.BadRequestException;
import com.dsa.analyzer.security.JwtService;
import com.dsa.analyzer.security.UserPrincipal;
import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 86400000L);

        authService = new AuthService(userRepository, passwordEncoder, jwtService, authenticationManager);

        sampleUser = User.builder()
                .id(1L)
                .name("Alice Developer")
                .email("alice@example.com")
                .passwordHash(passwordEncoder.encode("password123"))
                .role(Role.ROLE_USER)
                .build();
    }

    @Test
    void register_shouldSucceedWhenEmailIsUnique() {
        RegisterRequest request = new RegisterRequest("Alice Developer", "alice@example.com", "password123");

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getUser().getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getUser().getName()).isEqualTo("Alice Developer");
        assertThat(response.getUser().getRole()).isEqualTo(Role.ROLE_USER);
        assertThat(jwtService.extractUsername(response.getToken())).isEqualTo("alice@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowBadRequestExceptionWhenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest("Alice Developer", "alice@example.com", "password123");

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("An account with this email already exists");
    }

    @Test
    void login_shouldSucceedWithValidCredentials() {
        LoginRequest request = new LoginRequest("alice@example.com", "password123");
        UserPrincipal principal = UserPrincipal.create(sampleUser);
        Authentication authResult = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authResult);
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getUser().getEmail()).isEqualTo("alice@example.com");
        assertThat(jwtService.extractUsername(response.getToken())).isEqualTo("alice@example.com");
    }

    @Test
    void getCurrentUser_shouldReturnUserResponse() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sampleUser));

        UserResponse response = authService.getCurrentUser("alice@example.com");

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getName()).isEqualTo("Alice Developer");
    }
}
