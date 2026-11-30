package com.bookhive.authservice.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private org.springframework.security.core.userdetails.UserDetails user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey",
                "bookhiveSecretKey2024BookHiveSecretKey2024BookHiveSecretKey2024XYZ");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 60_000L);
        user = User.withUsername("reader").password("encoded").roles("USER").build();
    }

    @Test
    void generatedTokenIsValidForItsUser() {
        String token = jwtService.generateToken(user, "USER");

        assertEquals("reader", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void tokenForDifferentUserIsRejected() {
        String token = jwtService.generateToken(user, "USER");

        assertFalse(jwtService.isTokenValid(token,
                User.withUsername("other").password("encoded").roles("USER").build()));
    }

    @Test
    void malformedTokenIsRejectedByParser() {
        assertThrows(RuntimeException.class, () -> jwtService.extractUsername("not-a-jwt"));
    }

    @Test
    void expiredTokenIsNotValid() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1L);
        String token = jwtService.generateToken(user, "USER");

        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(token, user));
    }
}
