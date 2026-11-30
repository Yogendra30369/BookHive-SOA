
package com.bookhive.authservice.controller;

import com.bookhive.authservice.service.AuthService;
import com.bookhive.authservice.security.JwtService;

import org.junit.jupiter.api.Test;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private final AuthService authService = mock(AuthService.class);

    private final JwtService jwtService = mock(JwtService.class);

    private final MockMvc mockMvc =
        MockMvcBuilders.standaloneSetup(
            new AuthController(authService, jwtService)
        ).build();

    @Test
    void healthEndpointReturnsOk() throws Exception {

        mockMvc.perform(get("/api/auth/health"))
            .andExpect(status().isOk())
            .andExpect(content().string("Auth Service is running"));
    }

    @Test
    void usersEndpointReturnsServiceResult() throws Exception {

        when(authService.getAllUsers()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/auth/users"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));

        verify(authService).getAllUsers();
    }

    @Test
    void validateTokenReturnsOk() throws Exception {

        when(jwtService.extractUsername("valid-token"))
            .thenReturn("admin");

        mockMvc.perform(post("/api/auth/validate")
                .contentType("application/json")
                .content("{\"token\":\"valid-token\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valid").value(true))
            .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void validateTokenReturnsUnauthorized() throws Exception {

        when(jwtService.extractUsername("invalid-token"))
            .thenThrow(new io.jsonwebtoken.JwtException("Invalid token"));

        mockMvc.perform(post("/api/auth/validate")
                .contentType("application/json")
                .content("{\"token\":\"invalid-token\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.valid").value(false));
    }

    @Test
    void validateTokenReturnsBadRequestForEmptyToken() throws Exception {

        mockMvc.perform(post("/api/auth/validate")
                .contentType("application/json")
                .content("{\"token\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.valid").value(false));
    }
}
