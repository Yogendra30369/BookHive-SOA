package com.bookhive.bookservice.security;

import com.bookhive.bookservice.config.SecurityConfig;
import com.bookhive.bookservice.controller.BookController;
import com.bookhive.bookservice.dto.BookRequest;
import com.bookhive.bookservice.model.Book;
import com.bookhive.bookservice.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@WebMvcTest(
        controllers = BookController.class,
        properties = {
                "app.jwt.secret=unit-test-signing-key-with-at-least-32-bytes",
                "app.internal-service-token=unit-test-service-token-with-at-least-32-characters"
        })
@AutoConfigureMockMvc
@Import({SecurityConfig.class, InternalServiceAuthenticationFilter.class})
class BookSecurityTest {

    @Autowired MockMvc mockMvc;
    @MockBean BookService bookService;

    @Test
    void anonymousCannotCreateBooks() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType("application/json")
                        .content(validBookRequest()))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(bookService);
    }

    @Test
    void regularUserCannotCreateBooks() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType("application/json")
                        .content(validBookRequest()))
                .andExpect(status().isForbidden());
        verifyNoInteractions(bookService);
    }

    @Test
    void adminCanCreateBooks() throws Exception {
        when(bookService.addBook(any(BookRequest.class))).thenReturn(Book.builder().bookId(1L).build());
        mockMvc.perform(post("/api/books")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType("application/json")
                        .content(validBookRequest()))
                .andExpect(status().isCreated());
        verify(bookService).addBook(any(BookRequest.class));
    }

    private String validBookRequest() {
        return "{\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"totalCopies\":3,\"availableCopies\":3}";
    }
}
