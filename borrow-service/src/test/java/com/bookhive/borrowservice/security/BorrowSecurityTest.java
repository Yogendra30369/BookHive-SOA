package com.bookhive.borrowservice.security;

import com.bookhive.borrowservice.config.SecurityConfig;
import com.bookhive.borrowservice.controller.BorrowController;
import com.bookhive.borrowservice.service.BorrowService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = BorrowController.class,
        properties = "app.jwt.secret=unit-test-signing-key-with-at-least-32-bytes")
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class BorrowSecurityTest {

    @Autowired MockMvc mockMvc;
    @MockBean BorrowService borrowService;

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/api/borrows/health")).andExpect(status().isOk());
    }

    @Test
    void regularUserCannotListAllBorrows() throws Exception {
        mockMvc.perform(get("/api/borrows")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListAllBorrows() throws Exception {
        mockMvc.perform(get("/api/borrows")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
        verify(borrowService).getAllBorrows();
    }

    @Test
    void anonymousCannotReserveBooks() throws Exception {
        mockMvc.perform(post("/api/borrows/reserve")
                        .contentType("application/json")
                        .content("{\"bookId\":1}"))
                .andExpect(status().isUnauthorized());
    }
}
