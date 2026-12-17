package com.dsa.analyzer.config;

import com.dsa.analyzer.user.Role;
import com.dsa.analyzer.user.User;
import com.dsa.analyzer.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@dsaanalyzer.com}")
    private String adminEmail;

    @Value("${app.admin.name:System Admin}")
    private String adminName;

    @Value("${app.admin.password:Admin@123456}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String normalizedAdminEmail = adminEmail.trim().toLowerCase();

        if (!userRepository.existsByEmail(normalizedAdminEmail)) {
            User admin = User.builder()
                    .name(adminName.trim())
                    .email(normalizedAdminEmail)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(Role.ROLE_ADMIN)
                    .build();

            userRepository.save(admin);
            log.info("Initialized default ADMIN user with email: {}", normalizedAdminEmail);
        } else {
            log.debug("ADMIN user with email {} already exists.", normalizedAdminEmail);
        }
    }
}
