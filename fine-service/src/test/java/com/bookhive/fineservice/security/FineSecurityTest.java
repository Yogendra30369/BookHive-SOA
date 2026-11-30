package com.bookhive.fineservice.security;

import com.bookhive.fineservice.config.SecurityConfig;
import com.bookhive.fineservice.controller.FineController;
import com.bookhive.fineservice.model.Fine;
import com.bookhive.fineservice.service.FineService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = FineController.class,
        properties = {
                "app.jwt.secret=unit-test-signing-key-with-at-least-32-bytes",
                "app.internal-service-token=unit-test-service-token-with-at-least-32-characters"
        })
@AutoConfigureMockMvc
@Import({SecurityConfig.class, InternalServiceAuthenticationFilter.class})
class FineSecurityTest {

    @Autowired MockMvc mockMvc;
    @MockBean FineService fineService;

    @Test
    void regularUserCannotListAllFines() throws Exception {
        mockMvc.perform(get("/api/fines")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void internalServiceCredentialCanCreateFine() throws Exception {
        when(fineService.createFine(any())).thenReturn(
                Fine.builder().fineId(1L).status(Fine.FineStatus.UNPAID).build());

        mockMvc.perform(post("/api/fines/create")
                        .header("X-Internal-Service-Token",
                                "unit-test-service-token-with-at-least-32-characters")
                        .contentType("application/json")
                        .content("{\"borrowId\":1,\"userId\":2,\"amount\":5.0,\"daysLate\":2,\"ratePerDay\":2.5}"))
                .andExpect(status().isCreated());
    }

    @Test
    void internalServiceCredentialCannotAccessUserFineList() throws Exception {
        mockMvc.perform(get("/api/fines")
                        .header("X-Internal-Service-Token",
                                "unit-test-service-token-with-at-least-32-characters"))
                .andExpect(status().isUnauthorized());
    }
}
