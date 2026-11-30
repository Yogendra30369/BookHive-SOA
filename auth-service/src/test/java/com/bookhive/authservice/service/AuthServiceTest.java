package com.bookhive.authservice.service;

import com.bookhive.authservice.dto.LoginRequest;
import com.bookhive.authservice.dto.RegisterRequest;
import com.bookhive.authservice.dto.ResetPasswordRequest;
import com.bookhive.authservice.model.User;
import com.bookhive.authservice.repository.UserRepository;
import com.bookhive.authservice.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuthenticationManager authenticationManager;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(userRepository, passwordEncoder, jwtService, authenticationManager);
    }

    @Test
    void registerCreatesUserAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("reader", "reader@kluniversity.in", "Good@123", "USER");
        when(userRepository.existsByUsername("reader")).thenReturn(false);
        when(userRepository.existsByEmail("reader@kluniversity.in")).thenReturn(false);
        when(passwordEncoder.encode("Good@123")).thenReturn("encoded");
        when(userRepository.findByUsernameOrEmail("reader", "reader"))
                .thenReturn(Optional.of(User.builder().username("reader").email("reader@kluniversity.in")
                        .password("encoded").role(User.Role.USER).build()));
        when(jwtService.generateToken(any(), eq("USER"), any())).thenReturn("token");

        var response = service.register(request);

        assertEquals("token", response.getToken());
        assertEquals("reader", response.getUsername());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerRejectsNonUniversityEmail() {
        RegisterRequest request = new RegisterRequest("reader", "reader@example.com", "Good@123", "USER");

        RuntimeException error = assertThrows(RuntimeException.class, () -> service.register(request));

        assertTrue(error.getMessage().contains("official KL University"));
        verifyNoInteractions(userRepository);
    }

    @Test
    void loginAuthenticatesAndGeneratesToken() {
        User user = User.builder().username("reader").email("reader@kluniversity.in")
                .password("encoded").role(User.Role.USER).build();
        when(userRepository.findByUsernameOrEmail("reader", "reader")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(), eq("USER"), any())).thenReturn("login-token");

        var response = service.login(new LoginRequest("reader", "Good@123"));

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertEquals("login-token", response.getToken());
    }

    @Test
    void resetPasswordRejectsUnknownAccount() {
        when(userRepository.findByUsernameOrEmail("missing", "missing")).thenReturn(Optional.empty());

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setIdentifier("missing");
        request.setCurrentPassword("Current@123");
        request.setNewPassword("New@123");
        assertThrows(UsernameNotFoundException.class, () -> service.resetPassword(request, "missing"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registrationIgnoresRequestedAdminRole() {
        RegisterRequest request = new RegisterRequest("reader", "reader@kluniversity.in", "Good@123", "ADMIN");
        when(userRepository.existsByUsername("reader")).thenReturn(false);
        when(userRepository.existsByEmail("reader@kluniversity.in")).thenReturn(false);
        when(passwordEncoder.encode("Good@123")).thenReturn("encoded");
        when(userRepository.findByUsernameOrEmail("reader", "reader"))
                .thenReturn(Optional.of(User.builder().username("reader").email("reader@kluniversity.in")
                        .password("encoded").role(User.Role.USER).build()));
        when(jwtService.generateToken(any(), eq("USER"), any())).thenReturn("token");

        var response = service.register(request);

        assertEquals("USER", response.getRole());
        verify(jwtService).generateToken(any(), eq("USER"), any());
    }
}
