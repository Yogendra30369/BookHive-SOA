
package com.bookhive.authservice.controller;

import com.bookhive.authservice.dto.AuthResponse;
import com.bookhive.authservice.dto.LoginRequest;
import com.bookhive.authservice.dto.RegisterRequest;
import com.bookhive.authservice.dto.ResetPasswordRequest;
import com.bookhive.authservice.service.AuthService;
import com.bookhive.authservice.security.JwtService;

import io.jsonwebtoken.JwtException;

import org.springframework.http.ResponseEntity;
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
            @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<AuthResponse> resetPassword(
            @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authService.resetPassword(request));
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
    public ResponseEntity<List<com.bookhive.authservice.model.User>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }
}
