
package com.bookhive.authservice.controller;

import com.bookhive.authservice.dto.AuthResponse;
import com.bookhive.authservice.dto.LoginRequest;
import com.bookhive.authservice.dto.RegisterRequest;
import com.bookhive.authservice.dto.ResetPasswordRequest;
import com.bookhive.authservice.dto.UserResponse;
import com.bookhive.authservice.service.AuthService;
import com.bookhive.authservice.security.JwtService;

import io.jsonwebtoken.JwtException;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<AuthResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(authService.resetPassword(request, userDetails.getUsername()));
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(
            @RequestBody Map<String, String> request) {

        try {
            String token = request.get("token");

            if (token == null || token.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "valid", false,
                    "message", "Token is required"
                ));
            }

            String username = jwtService.extractUsername(token);

            return ResponseEntity.ok(Map.of(
                "valid", true,
                "username", username,
                "message", "Token is valid"
            ));

        } catch (JwtException | IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of(
                "valid", false,
                "message", "Invalid or expired token"
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Auth Service is running");
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers().stream().map(UserResponse::from).toList());
    }
}
