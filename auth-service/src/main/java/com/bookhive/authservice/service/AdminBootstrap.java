package com.bookhive.authservice.service;

import com.bookhive.authservice.model.User;
import com.bookhive.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String email;
    private final String password;

    public AdminBootstrap(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap-admin.username:}") String username,
            @Value("${app.bootstrap-admin.email:}") String email,
            @Value("${app.bootstrap-admin.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean configured = !username.isBlank() || !email.isBlank() || !password.isBlank();
        if (!configured) {
            return;
        }
        if (username.isBlank() || email.isBlank() || password.length() < 12
                || !password.matches(".*[A-Z].*")
                || !password.matches(".*[a-z].*")
                || !password.matches(".*[0-9].*")
                || !password.matches(".*[^A-Za-z0-9].*")) {
            throw new IllegalStateException(
                    "Configure bootstrap admin username, email, and a strong password of at least 12 characters together");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        Optional<User> existingUser = userRepository.findByUsernameOrEmail(username, normalizedEmail);
        if (existingUser.isPresent()
                && existingUser.get().getUsername().equals(username)
                && existingUser.get().getEmail().equalsIgnoreCase(normalizedEmail)
                && existingUser.get().getRole() == User.Role.ADMIN) {
            return;
        }
        if (existingUser.isPresent()) {
            throw new IllegalStateException(
                    "Bootstrap admin username or email already exists; refusing to overwrite an existing account");
        }
        User admin = User.builder()
                .username(username)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .role(User.Role.ADMIN)
                .build();
        userRepository.save(admin);
    }
}
